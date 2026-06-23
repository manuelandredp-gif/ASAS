package com.importease.proyecto.controller;

import com.google.gson.Gson;
import com.importease.proyecto.model.HsCode;
import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.repository.HsCodeRepositorio;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.RiskScoringServicio;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.ServletRequestSupport;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

@WebServlet("/api/riesgo/*")
public class RiesgoControlador extends HttpServlet {
    private HsCodeRepositorio hsDao = new HsCodeRepositorio();
    private UsuarioRepositorio usuarioDao = new UsuarioRepositorio();
    private Gson gson = new Gson();
    private JsonResponseWriter jsonResponseWriter = new JsonResponseWriter(gson);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        if ("/evaluar".equals(path)) {
            try {
                Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
                if (usuarioId == null) {
                    return;
                }
                String hsCode = req.getParameter("hsCode");
                String cifRaw = req.getParameter("cif");
                BigDecimal cif = cifRaw == null || cifRaw.isBlank() ? BigDecimal.ZERO : new BigDecimal(cifRaw);
                int confianza = parseInt(req.getParameter("confianza"), 100);
                boolean clasificacionPendiente = parseBoolean(req.getParameter("clasificacionPendiente"));
                boolean requierePermiso = parseBoolean(req.getParameter("permisos"));
                boolean documentosPendientes = parseBoolean(req.getParameter("documentosPendientes"));
                String tipoUso = req.getParameter("tipo");
                String paisOrigen = req.getParameter("paisOrigen");

                HsCode hs = hsDao.obtenerPorCodigo(hsCode);
                Usuario usuario = usuarioDao.buscarPorId(usuarioId);
                RiskScoringServicio.ResultadoRiesgo riesgo = RiskScoringServicio.evaluarRiesgo(
                    cif,
                    hs,
                    usuario,
                    confianza,
                    clasificacionPendiente,
                    requierePermiso,
                    documentosPendientes,
                    tipoUso,
                    paisOrigen
                );

                out.print(gson.toJson(riesgo));
            } catch (NumberFormatException | NullPointerException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Parametros invalidos\"}");
            }
        } else {
            resp.setStatus(404);
            out.print("{\"error\":\"Endpoint no encontrado\"}");
        }
    }

    private int parseInt(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.replaceAll("[^0-9-]", ""));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        String text = value.trim().toLowerCase();
        return "true".equals(text) || "1".equals(text) || "si".equals(text) || "yes".equals(text);
    }
}
