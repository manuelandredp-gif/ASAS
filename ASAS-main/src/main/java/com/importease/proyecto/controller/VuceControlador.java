package com.importease.proyecto.controller;

import com.google.gson.Gson;
import com.importease.proyecto.service.ArancelServicio;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.VuceValidadorServicio;
import com.importease.proyecto.model.HsCode;
import com.importease.proyecto.util.JsonResponseWriter;
import com.importease.proyecto.util.ServletRequestSupport;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/vuce/*")
public class VuceControlador extends HttpServlet {
    private final VuceValidadorServicio validator = new VuceValidadorServicio();
    private final Gson gson = new Gson();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter(gson);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String path = req.getPathInfo();
            if (path == null) path = "";
            Integer usuarioId = ServletRequestSupport.requireAuthenticatedUserId(req, resp, jsonResponseWriter);
            if (usuarioId == null) {
                return;
            }

            switch (path) {
                case "/validar": {
                    handleValidar(req, resp, usuarioId);
                    break;
                }
                case "/procedimientos": {
                    jsonResponseWriter.write(resp, 200, validator.listarProcedimientos());
                    break;
                }
                case "/mercancias-restringidas": {
                    String partida = req.getParameter("partida");
                    jsonResponseWriter.write(resp, 200, validator.consultarMercanciasRestringidas(partida));
                    break;
                }
                case "/verificar-dr": {
                    String num = req.getParameter("numero");
                    String tipo = req.getParameter("tipo");
                    jsonResponseWriter.write(resp, 200, validator.verificarDocumentoResolutivo(num, tipo != null ? tipo : "DR"));
                    break;
                }
                case "/verificar-suce": {
                    String ruc = req.getParameter("ruc");
                    String suce = req.getParameter("suce");
                    jsonResponseWriter.write(resp, 200, validator.verificarSUCE(ruc, suce));
                    break;
                }
                default:
                    jsonResponseWriter.write(resp, 404, Map.of("error", "Endpoint no encontrado"));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error en doGet de VuceControlador", e);
            jsonResponseWriter.write(resp, 500, Map.of("error", "Error interno del servidor"));
        }
    }

    private void handleValidar(HttpServletRequest req, HttpServletResponse resp, Integer usuarioId) throws IOException {
        String hsCode  = req.getParameter("hsCode");
        String producto = req.getParameter("producto");

        if (hsCode != null) {
            hsCode = hsCode.trim().replaceAll("[^\\d]", "");
            if (hsCode.length() > 12) hsCode = hsCode.substring(0, 12);
        }
        if (producto != null) {
            producto = producto.trim();
            if (producto.length() > 100) producto = producto.substring(0, 100);
            producto = com.importease.proyecto.service.HtmlUtil.escape(producto);
        }

        Map<String, Object> resultado = validator.validar(hsCode, producto);

        if (resultado != null && (boolean)resultado.getOrDefault("encontrado", false) && usuarioId != null) {
            String finalCode = (String)resultado.get("codigo");
            HsCode hs = new ArancelServicio().consultarArancelLocal(finalCode);
            if (hs != null) {
                new ArancelServicio().registrarAuditoria(usuarioId, hs, "AUDITORIA");
            }
        }

        jsonResponseWriter.write(resp, 200, resultado);
    }
}
