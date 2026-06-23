package com.importease.proyecto.service;

import com.importease.proyecto.service.login.SesionServicio;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * Filtro global de autenticación.
 * Configurado en web.xml para controlar orden de ejecución.
 */
public class AuthFilter implements Filter {

    private final SesionServicio sesionServicio = new SesionServicio();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String rawUri = req.getRequestURI();
        String uri;
        try {
            uri = new URI(rawUri).normalize().getPath();
        } catch (URISyntaxException e) {
            uri = rawUri;
        }

        if (uri.contains("/api/permiso/")) {
            res.setHeader("X-Deprecated-Endpoint", "true");
            res.setHeader("X-New-Endpoint", req.getContextPath() + uri.substring(uri.indexOf("/api/permiso/")).replace("/api/permiso/", "/api/permisos/"));
        }
        String pathInfo = req.getPathInfo();

        java.util.Set<String> publicPaths = java.util.Set.of(
            "/login", "/logout", "/registro", "/captcha", "/validarRuc", "/recuperar", "/resetear",
            "/monitoreo/health", "/monitoreo/metrics"
        );
        if (pathInfo != null && publicPaths.contains(pathInfo)) {
            chain.doFilter(request, response);
            return;
        }
        boolean isPublicAdmin = uri.endsWith("/api/admin/auth/login")
                || uri.endsWith("/api/admin/sistema/ping")
                || uri.endsWith("/api/admin/sistema/health")
                || uri.endsWith("/api/admin/auth/password-reset/request");
        if (isPublicAdmin) {
            chain.doFilter(request, response);
            return;
        }

        String cp = req.getContextPath();
        boolean isPublic = false;
        for (String p : publicPaths) {
            if (uri.equals(cp + "/api" + p) || uri.equals(cp + p) || uri.equals(cp + "/api/usuario" + p)) {
                isPublic = true;
                break;
            }
        }
        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        boolean publicTendencias = "POST".equalsIgnoreCase(req.getMethod())
                && uri.equals(cp + "/api/tendencias/registrar");
        if (publicTendencias) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().print("{\"error\":\"Sesión no válida. Inicie sesión.\"}");
            return;
        }

        // Validar que para cualquier otro endpoint de admin, el perfil sea admin o rol administrativo valido y tenga permisos
        if (uri.contains("/api/admin/")) {
            String perfil = (String) session.getAttribute("usuarioPerfil");
            if (perfil == null || !isAdministrativeProfile(perfil)) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.setContentType("application/json");
                res.setCharacterEncoding("UTF-8");
                res.getWriter().print("{\"error\":\"Acceso denegado: Se requiere un rol administrativo valido.\"}");
                return;
            }

            // Validar permiso específico
            String requiredPermission = getRequiredPermission(uri, req.getMethod(), req.getContextPath());
            if (requiredPermission != null) {
                java.util.List<String> userPermissions = (java.util.List<String>) session.getAttribute("usuarioPermisos");
                if (userPermissions == null || !userPermissions.contains(requiredPermission)) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    res.setContentType("application/json");
                    res.setCharacterEncoding("UTF-8");
                    res.getWriter().print("{\"error\":\"Acceso denegado: No cuenta con el permiso " + requiredPermission + ".\"}");
                    return;
                }
            }
        }

        if (!sesionServicio.validarYRefrescarSesion(req)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().print("{\"error\":\"Sesión no válida. Inicie sesión.\"}");
            return;
        }

        String perfil = (String) session.getAttribute("usuarioPerfil");
        String method = req.getMethod();
        if ("consultor".equalsIgnoreCase(perfil)) {
            boolean isWriteOperation = !"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method) && !"OPTIONS".equalsIgnoreCase(method);
            if (isWriteOperation) {
                boolean isLogoutOrPrefs = uri.endsWith("/logout") || uri.endsWith("/preferencias");
                if (!isLogoutOrPrefs) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    res.setContentType("application/json");
                    res.setCharacterEncoding("UTF-8");
                    res.getWriter().print("{\"error\":\"Acceso denegado: El rol Consultor solo tiene permisos de lectura.\"}");
                    return;
                }
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            TipoCambioServicio.limpiarThreadLocal();
        }
    }

    public static boolean isAdministrativeProfile(String perfil) {
        if (perfil == null) return false;
        String p = perfil.toUpperCase();
        return "ADMIN".equals(p) || "SUPER_ADMIN".equals(p) || "OPERADOR_ADUANERO".equals(p) 
            || "REVISOR_DOCUMENTAL".equals(p) || "GESTOR_CATALOGOS".equals(p) 
            || "GESTOR_CONTENIDO".equals(p) || "AUDITOR".equals(p);
    }

    public static java.util.List<String> getPermissionsForPerfil(String perfil) {
        if (perfil == null) return java.util.Collections.emptyList();
        String p = perfil.toUpperCase();
        if ("SUPER_ADMIN".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "USERS:VIEW", "USERS:CREATE", "USERS:UPDATE", "USERS:BLOCK", "USERS:RESET_PASSWORD",
                "ROLES:VIEW", "ROLES:ASSIGN", "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION",
                "DOCUMENTS:VIEW", "DOCUMENTS:APPROVE", "DOCUMENTS:OBSERVE", "DOCUMENTS:REJECT", "DOCUMENTS:DOWNLOAD",
                "CATALOGS:VIEW", "CATALOGS:CREATE", "CATALOGS:UPDATE", "RESTRICTIONS:VIEW", "RESTRICTIONS:CREATE", "RESTRICTIONS:UPDATE", "RESTRICTIONS:DEACTIVATE",
                "CONTENT:VIEW", "CONTENT:CREATE", "CONTENT:UPDATE", "CONTENT:PUBLISH", "CONTENT:HIDE",
                "AUDIT:VIEW", "AUDIT:EXPORT", "REPORTS:VIEW", "REPORTS:EXPORT", "CONFIG:VIEW", "CONFIG:UPDATE",
                "ENTITIES:VIEW", "ENTITIES:CREATE", "ENTITIES:UPDATE", "SOURCES:VIEW", "SOURCES:CREATE", "SOURCES:UPDATE"
            );
        } else if ("ADMIN".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "USERS:VIEW", "USERS:CREATE", "USERS:UPDATE", "USERS:BLOCK", "USERS:RESET_PASSWORD",
                "ROLES:VIEW", "ROLES:ASSIGN", "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION",
                "DOCUMENTS:VIEW", "DOCUMENTS:APPROVE", "DOCUMENTS:OBSERVE", "DOCUMENTS:REJECT", "DOCUMENTS:DOWNLOAD",
                "CATALOGS:VIEW", "CATALOGS:CREATE", "CATALOGS:UPDATE", "RESTRICTIONS:VIEW", "RESTRICTIONS:CREATE", "RESTRICTIONS:UPDATE",
                "CONTENT:VIEW", "CONTENT:CREATE", "CONTENT:UPDATE", "AUDIT:VIEW", "REPORTS:VIEW", "REPORTS:EXPORT", "CONFIG:VIEW", "CONFIG:UPDATE"
            );
        } else if ("OPERADOR_ADUANERO".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "EXPEDIENTS:VIEW", "DOCUMENTS:VIEW", "DOCUMENTS:DOWNLOAD", "CATALOGS:VIEW", "RESTRICTIONS:VIEW", "REPORTS:VIEW"
            );
        } else if ("REVISOR_DOCUMENTAL".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION",
                "DOCUMENTS:VIEW", "DOCUMENTS:APPROVE", "DOCUMENTS:OBSERVE", "DOCUMENTS:REJECT", "DOCUMENTS:DOWNLOAD"
            );
        } else if ("GESTOR_CATALOGOS".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "CATALOGS:VIEW", "CATALOGS:CREATE", "CATALOGS:UPDATE"
            );
        } else if ("GESTOR_CONTENIDO".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "CONTENT:VIEW", "CONTENT:CREATE", "CONTENT:UPDATE", "CONTENT:PUBLISH", "CONTENT:HIDE"
            );
        } else if ("AUDITOR".equals(p)) {
            return java.util.List.of(
                "DASHBOARD:VIEW", "AUDIT:VIEW", "REPORTS:VIEW", "REPORTS:EXPORT"
            );
        }
        return java.util.Collections.emptyList();
    }

    private String getRequiredPermission(String uri, String method, String contextPath) {
        String path = uri;
        if (contextPath != null && !contextPath.isEmpty()) {
            if (path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
        }
        
        if (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        path = path.replaceAll("//+", "/");

        if (path.startsWith("/api/admin/auth/")) {
            return null;
        }
        if (path.equals("/api/admin/dashboard")) {
            return "DASHBOARD:VIEW";
        }
        
        if (path.startsWith("/api/admin/usuarios")) {
            if (path.endsWith("/actividad")) {
                return "AUDIT:VIEW";
            }
            if (path.endsWith("/roles")) {
                return "ROLES:ASSIGN";
            }
            if (path.endsWith("/reset-password")) {
                return "USERS:RESET_PASSWORD";
            }
            if ("GET".equalsIgnoreCase(method)) {
                return "USERS:VIEW";
            }
            if ("POST".equalsIgnoreCase(method)) {
                return "USERS:CREATE";
            }
            if ("PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                return "USERS:UPDATE";
            }
        }
        
        if (path.startsWith("/api/admin/documentos")) {
            if (path.endsWith("/descargar")) {
                return "DOCUMENTS:DOWNLOAD";
            }
            if (path.endsWith("/aprobar")) {
                return "DOCUMENTS:APPROVE";
            }
            if (path.endsWith("/observar")) {
                return "DOCUMENTS:OBSERVE";
            }
            if (path.endsWith("/rechazar")) {
                return "DOCUMENTS:REJECT";
            }
            return "DOCUMENTS:VIEW";
        }
        
        if (path.startsWith("/api/admin/expedientes")) {
            if (path.endsWith("/estado")) {
                return "EXPEDIENTS:CHANGE_STATUS";
            }
            if (path.endsWith("/observacion")) {
                return "EXPEDIENTS:ADD_OBSERVATION";
            }
            return "EXPEDIENTS:VIEW";
        }
        
        if (path.startsWith("/api/admin/catalogos")) {
            if ("GET".equalsIgnoreCase(method)) {
                return "CATALOGS:VIEW";
            }
            if ("POST".equalsIgnoreCase(method)) {
                return "CATALOGS:CREATE";
            }
            if ("PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                return "CATALOGS:UPDATE";
            }
        }

        if (path.startsWith("/api/admin/restricciones")) {
            if ("GET".equalsIgnoreCase(method)) {
                return "RESTRICTIONS:VIEW";
            }
            if ("POST".equalsIgnoreCase(method)) {
                return "RESTRICTIONS:CREATE";
            }
            if ("PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                return "RESTRICTIONS:UPDATE";
            }
            if ("DELETE".equalsIgnoreCase(method)) {
                return "RESTRICTIONS:DEACTIVATE";
            }
        }
        
        if (path.startsWith("/api/admin/contenido")) {
            if ("GET".equalsIgnoreCase(method)) {
                return "CONTENT:VIEW";
            }
            if ("POST".equalsIgnoreCase(method)) {
                return "CONTENT:CREATE";
            }
            if ("PUT".equalsIgnoreCase(method)) {
                return "CONTENT:UPDATE";
            }
            if ("DELETE".equalsIgnoreCase(method)) {
                return "CONTENT:HIDE";
            }
        }
        
        if (path.startsWith("/api/admin/auditoria")) {
            return "AUDIT:VIEW";
        }
        
        if (path.startsWith("/api/admin/reportes")) {
            if (path.endsWith("/exportar")) {
                return "REPORTS:EXPORT";
            }
            return "REPORTS:VIEW";
        }
        
        if (path.startsWith("/api/admin/configuracion")) {
            if ("GET".equalsIgnoreCase(method)) {
                return "CONFIG:VIEW";
            }
            if ("PUT".equalsIgnoreCase(method) || "POST".equalsIgnoreCase(method)) {
                return "CONFIG:UPDATE";
            }
        }
        
        return null;
    }

    @Override
    public void destroy() {}
}
