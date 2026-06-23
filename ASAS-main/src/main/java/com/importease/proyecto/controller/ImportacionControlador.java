package com.importease.proyecto.controller;

import com.google.gson.Gson;
import com.importease.proyecto.dto.CotizacionRequestDTO;
import com.importease.proyecto.dto.CotizacionResponseDTO;
import com.importease.proyecto.dto.GuardarBorradorRequestDTO;
import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.repository.BorradorRepositorio;
import com.importease.proyecto.repository.ImportacionRepositorio;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.PdfServicio;
import com.importease.proyecto.service.importacion.CotizacionRateLimiter;
import com.importease.proyecto.service.importacion.CotizacionServicio;
import com.importease.proyecto.service.importacion.ImportacionStateMachine;
import com.importease.proyecto.service.importacion.ImportacionFlujoServicio;
import com.importease.proyecto.util.CsrfUtil;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.RequestBodyParser;
import com.importease.proyecto.util.ServletRequestSupport;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/api/importacion/*")
public class ImportacionControlador extends HttpServlet {

    private final ImportacionRepositorio importacionRepositorio = new ImportacionRepositorio();
    private final BorradorRepositorio borradorRepositorio = new BorradorRepositorio();
    private final UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();
    private final Gson gson = new Gson();
    private final RequestBodyParser requestBodyParser = new RequestBodyParser(gson);
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter(gson);
    private final CotizacionServicio cotizacionServicio = new CotizacionServicio();
    private final CotizacionRateLimiter cotizacionRateLimiter = new CotizacionRateLimiter();
    private final ImportacionStateMachine stateMachine = new ImportacionStateMachine();
    private final ImportacionFlujoServicio importacionFlujoServicio = new ImportacionFlujoServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        HttpSession session = req.getSession(false);
        Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(session, resp, jsonResponseWriter);
        if (usuarioId == null) {
            return;
        }

        try {
            if ("/listar".equals(path)) {
                try (Connection con = ConexionDB.obtenerConexion()) {
                    List<Importacion> importaciones = importacionRepositorio.listarPorUsuario(con, usuarioId);
                    jsonResponseWriter.write(resp, 200, importaciones);
                }
            } else if ("/cronograma".equals(path)) {
                jsonResponseWriter.write(resp, 200, importacionFlujoServicio.calcularCronograma(
                    req.getParameter("hsCode"),
                    req.getParameter("tipo"),
                    req.getParameter("fob"),
                    req.getParameter("riesgo"),
                    req.getParameter("documentosPendientes"),
                    req.getParameter("permisos"),
                    req.getParameter("clasificacionPendiente"),
                    req.getParameter("cantidad")
                ));
            } else if ("/costos-estimados".equals(path)) {
                jsonResponseWriter.write(resp, 200, importacionFlujoServicio.calcularCostosReferenciales(
                    req.getParameter("hsCode"),
                    req.getParameter("tipo"),
                    req.getParameter("fob"),
                    req.getParameter("flete"),
                    req.getParameter("seguro"),
                    req.getParameter("incoterm")
                ));
            } else if ("/estados".equals(path)) {
                jsonResponseWriter.write(resp, 200, stateMachine.estadosPublicos());
            } else if ("/dam/descargar".equals(path) || "/descargarPdf".equals(path)) {
                int id;
                try {
                    id = parseRequiredInt(req.getParameter("id"), "ID invalido");
                } catch (IllegalArgumentException e) {
                    jsonResponseWriter.write(resp, 400, Map.of("error", "ID invalido"));
                    return;
                }
                try (Connection con = ConexionDB.obtenerConexion()) {
                    Importacion imp = importacionRepositorio.buscarPorId(con, id);
                    if (imp != null && imp.getUsuarioId() == usuarioId) {
                        com.importease.proyecto.model.Usuario u = usuarioRepositorio.buscarPorId(usuarioId);
                        String razonSocial = (u != null) ? u.getRazonSocial() : (String) session.getAttribute("usuarioNombre");
                        String ruc = (u != null) ? u.getRuc() : (String) session.getAttribute("usuarioRuc");

                        byte[] pdf = new PdfServicio().generarPdfDam(imp, razonSocial, ruc);
                        String nombrePdf = imp.getNumeroDam();
                        if (nombrePdf == null || nombrePdf.isBlank()) {
                            nombrePdf = "EXPEDIENTE_" + imp.getId();
                        }
                        resp.setContentType("application/pdf");
                        resp.setHeader("Content-Disposition", "attachment; filename=PRE_DAM_" + nombrePdf + ".pdf");
                        resp.setContentLength(pdf.length);
                        resp.getOutputStream().write(pdf);
                    } else {
                        jsonResponseWriter.write(resp, 403, Map.of("error", "No autorizado para ver este documento"));
                    }
                }
            } else if ("/obtenerBorrador".equals(path)) {
                com.importease.proyecto.model.Borrador borrador = borradorRepositorio.obtenerBorrador(usuarioId);
                if (borrador != null) {
                    jsonResponseWriter.write(resp, 200, borrador);
                } else {
                    jsonResponseWriter.write(resp, 404, Map.of("error", "No se encontró borrador"));
                }
            } else {
                jsonResponseWriter.write(resp, 404, Map.of("error", "Ruta no encontrada"));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error en doGet de ImportacionControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno al procesar la solicitud de importacion."));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();

        HttpSession session = req.getSession(false);
        Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(session, resp, jsonResponseWriter);
        if (usuarioId == null) {
            return;
        }

        if ("/cotizar".equals(path)) {
            handleCotizar(req, resp, usuarioId);
            return;
        }

        try {
            if ("/eliminar".equals(path) && !CsrfUtil.validateRequest(req, resp)) {
                jsonResponseWriter.write(resp, 403, Map.of("error", "Token CSRF invalido"));
                return;
            }

            if ("/avanzar".equals(path)) {
                int importacionId = parseRequiredInt(req.getParameter("id"), "ID invalido");
                importacionFlujoServicio.avanzarAListaDespacho(
                    usuarioId,
                    importacionId,
                    req.getRequestedSessionId(),
                    req.getRemoteAddr(),
                    req.getHeader("User-Agent")
                );
                jsonResponseWriter.write(resp, 200, Map.of("success", true));
            } else if ("/cambiarEstado".equals(path)) {
                int importacionId = parseRequiredInt(req.getParameter("id"), "ID invalido");
                importacionFlujoServicio.cambiarEstado(
                    usuarioId,
                    importacionId,
                    req.getParameter("nuevoEstado"),
                    req.getRequestedSessionId(),
                    req.getRemoteAddr(),
                    req.getHeader("User-Agent")
                );
                jsonResponseWriter.write(resp, 200, Map.of("success", true));
            } else if ("/registrarDocumentoOperacion".equals(path)) {
                int importacionId = parseRequiredInt(req.getParameter("id"), "ID invalido");
                String tipo = req.getParameter("tipo");
                jsonResponseWriter.write(resp, 200, importacionFlujoServicio.registrarDocumentoOperacion(usuarioId, importacionId, tipo));
            } else if ("/guardarBorrador".equals(path)) {
                GuardarBorradorRequestDTO body = requestBodyParser.read(req, GuardarBorradorRequestDTO.class);
                if (body == null || body.getPasoActual() == null || body.getJsonBorrador() == null || body.getJsonBorrador().isBlank()) {
                    jsonResponseWriter.write(resp, 400, Map.of("error", "Datos incompletos para guardar el borrador"));
                    return;
                }

                boolean success = importacionFlujoServicio.guardarBorrador(usuarioId, body.getPasoActual(), body.getJsonBorrador());
                jsonResponseWriter.write(resp, 200, Map.of("success", success));
            } else if ("/eliminarBorrador".equals(path)) {
                boolean deleted = importacionFlujoServicio.eliminarBorrador(usuarioId);
                jsonResponseWriter.write(resp, 200, Map.of("success", deleted));
            } else if ("/eliminar".equals(path)) {
                int importacionId = parseRequiredInt(req.getParameter("id"), "ID invalido");
                boolean deleted = importacionFlujoServicio.eliminarImportacion(usuarioId, importacionId);
                if (!deleted) {
                    jsonResponseWriter.write(resp, 404, Map.of("error", "Importacion no encontrada o no autorizada"));
                    return;
                }
                jsonResponseWriter.write(resp, 200, Map.of("success", true));
            } else {
                jsonResponseWriter.write(resp, 404, Map.of("error", "Ruta no encontrada"));
            }
        } catch (SecurityException e) {
            jsonResponseWriter.write(resp, 403, Map.of("error", "No autorizado para modificar este recurso"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            jsonResponseWriter.write(resp, 400, Map.of("error", e.getMessage() != null ? e.getMessage() : "Solicitud invalida"));
        } catch (Exception e) {
            LoggerUtil.error("Error en doPost de ImportacionControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno al procesar la cotizacion o actualizacion."));
        }
    }

    private int parseRequiredInt(String raw, String errorMessage) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void handleCotizar(HttpServletRequest req, HttpServletResponse resp, int usuarioId) throws IOException {
        if (cotizacionRateLimiter.isLimited(req.getRemoteAddr())) {
            jsonResponseWriter.write(resp, 429, Map.of(
                "error",
                "Demasiadas solicitudes. Por favor, espera un minuto para volver a cotizar."
            ));
            return;
        }

        try {
            CotizacionRequestDTO cotizacionRequest = requestBodyParser.read(req, CotizacionRequestDTO.class);
            CotizacionResponseDTO responseDTO = cotizacionServicio.procesar(usuarioId, cotizacionRequest);
            int status = (cotizacionRequest != null && cotizacionRequest.isRealOperation() && responseDTO.isHasBlockingIssues()) ? 422 : 200;
            jsonResponseWriter.write(resp, status, responseDTO);
        } catch (IllegalArgumentException e) {
            jsonResponseWriter.write(resp, 400, Map.of(
                "error",
                e.getMessage() != null ? e.getMessage() : "Solicitud invalida"
            ));
        } catch (Exception e) {
            LoggerUtil.error("Error al procesar operacion de cotizacion", e);
            jsonResponseWriter.write(resp, 500, Map.of(
                "error",
                "Ocurrió un error al procesar la operación."
            ));
        }
    }
}
