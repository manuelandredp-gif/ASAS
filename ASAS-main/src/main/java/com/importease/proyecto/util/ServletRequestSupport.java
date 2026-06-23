package com.importease.proyecto.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

/**
 * Utilidades ligeras para controladores basados en servlets.
 * Centraliza la resolución de la identidad autenticada y las respuestas JSON de error.
 */
public final class ServletRequestSupport {

    private ServletRequestSupport() {
    }

    public static Integer authenticatedUserId(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object value = session.getAttribute("usuarioId");
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (!text.isEmpty()) {
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }

    public static Integer authenticatedUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return authenticatedUserId(request.getSession(false));
    }

    public static boolean isAuthenticated(HttpSession session) {
        if (session == null) {
            return false;
        }
        if (authenticatedUserId(session) != null) {
            return true;
        }
        return session.getAttribute("usuario") != null
                || session.getAttribute("usuarioPerfil") != null;
    }

    public static Integer requireAuthenticatedUserId(HttpSession session, HttpServletResponse resp, JsonResponseWriter writer) throws IOException {
        Integer userId = authenticatedUserId(session);
        if (userId == null) {
            writer.write(resp, 401, Map.of("error", "No autenticado"));
        }
        return userId;
    }

    public static Integer requireAuthenticatedUserId(HttpServletRequest request, HttpServletResponse resp, JsonResponseWriter writer) throws IOException {
        return requireAuthenticatedUserId(request != null ? request.getSession(false) : null, resp, writer);
    }

    public static void markDeprecatedEndpoint(HttpServletResponse resp, String message) {
        if (resp == null || message == null || message.isBlank()) {
            return;
        }
        resp.setHeader("X-Deprecated-Endpoint", message);
    }

    public static boolean belongsToAuthenticatedUser(HttpSession session, int userId) {
        Integer authenticatedUserId = authenticatedUserId(session);
        return authenticatedUserId != null && authenticatedUserId == userId;
    }
}
