package com.importease.proyecto.controller;

import com.importease.proyecto.dto.DocumentoDescargaResultadoDTO;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.documentos.DocumentoFlujoServicio;
import com.importease.proyecto.service.documentos.DocumentoGestionException;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.ServletRequestSupport;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

@WebServlet("/api/documentos/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 5,       // 5MB
    maxRequestSize = 1024 * 1024 * 10    // 10MB
)
public class DocumentoControlador extends HttpServlet {
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();
    private final DocumentoFlujoServicio documentoFlujoServicio = new DocumentoFlujoServicio();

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
                jsonResponseWriter.write(resp, 200, documentoFlujoServicio.listarDocumentos(usuarioId, req.getParameter("importacionId")));
            } else if ("/descargar".equals(path)) {
                DocumentoDescargaResultadoDTO descarga = documentoFlujoServicio.prepararDescarga(usuarioId, req.getParameter("id"));
                enviarDescarga(resp, descarga);
            } else {
                jsonResponseWriter.write(resp, 404, Map.of("error", "Ruta no encontrada"));
            }
        } catch (DocumentoGestionException e) {
            jsonResponseWriter.write(resp, e.getStatusCode(), Map.of("error", e.getMessage()));
        } catch (Exception e) {
            LoggerUtil.error("Error en doGet de DocumentoControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno del servidor"));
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

        try {
            if ("/subir".equals(path)) {
                jsonResponseWriter.write(
                    resp,
                    200,
                    documentoFlujoServicio.subirDocumento(
                        usuarioId,
                        req.getParameter("importacionId"),
                        req.getParameter("tipoDocumento"),
                        req.getPart("file"),
                        req.getRemoteAddr()
                    )
                );
            } else if ("/eliminar".equals(path)) {
                jsonResponseWriter.write(
                    resp,
                    200,
                    documentoFlujoServicio.eliminarDocumento(usuarioId, req.getParameter("id"), req.getRemoteAddr())
                );
            } else {
                jsonResponseWriter.write(resp, 404, Map.of("error", "Ruta no encontrada"));
            }
        } catch (DocumentoGestionException e) {
            jsonResponseWriter.write(resp, e.getStatusCode(), Map.of("error", e.getMessage()));
        } catch (Exception e) {
            LoggerUtil.error("Error en doPost de DocumentoControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno del servidor"));
        }
    }

    private void enviarDescarga(HttpServletResponse resp, DocumentoDescargaResultadoDTO descarga) throws IOException {
        File file = descarga.getFile();
        resp.setContentType(descarga.getContentType());
        resp.setContentLengthLong(file.length());
        resp.setHeader("Content-Disposition", String.format("attachment; filename=\"%s\"", descarga.getFileName()));

        try (FileInputStream inStream = new FileInputStream(file);
             OutputStream outStream = resp.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, bytesRead);
            }
        }
    }
}
