package com.importease.proyecto.service;

import com.importease.proyecto.service.login.SesionServicio;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class SessionFilter implements Filter {

    private final SesionServicio sesionServicio = new SesionServicio();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        if (uri.equals(contextPath + "/login.jsp") || uri.equals(contextPath + "/login") || uri.equals(contextPath + "/index.jsp") || uri.equals(contextPath + "/")) {
            chain.doFilter(request, response);
            return;
        }
        if (uri.equals(contextPath + "/registro.jsp") || uri.equals(contextPath + "/registro")
                || uri.equals(contextPath + "/recuperar.jsp")
                || uri.equals(contextPath + "/resetear-clave.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("usuarioId") != null;

        try {
            if (loggedIn) {
                if (!sesionServicio.validarYRefrescarSesion(req)) {
                    res.sendRedirect(req.getContextPath() + "/login.jsp");
                    return;
                }
                String perfil = (String) session.getAttribute("usuarioPerfil");
                if (uri.startsWith(contextPath + "/admin/")) {
                    if (!"admin".equalsIgnoreCase(perfil)) {
                        res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
                        return;
                    }
                }
                chain.doFilter(request, response);
            } else {
                res.sendRedirect(req.getContextPath() + "/login.jsp");
            }
        } finally {
            TipoCambioServicio.limpiarThreadLocal();
        }
    }

    @Override
    public void destroy() {}
}
