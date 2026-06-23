package com.importease.proyecto.service.login;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.model.UsuarioSesion;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.repository.UsuarioSesionRepositorio;
import com.importease.proyecto.service.CsrfUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;

public class SesionServicio {
    private final UsuarioSesionRepositorio usuarioSesionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public SesionServicio() {
        this(new UsuarioSesionRepositorio(), new UsuarioRepositorio());
    }

    public SesionServicio(UsuarioSesionRepositorio usuarioSesionRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.usuarioSesionRepositorio = usuarioSesionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public static void invalidarSesionesUsuario(Integer usuarioId) {
        if (usuarioId == null) {
            return;
        }
        new SesionServicio().cerrarTodasLasSesiones(usuarioId, "REINICIO_CREDENCIALES");
    }

    public void startAuthenticatedSession(HttpServletRequest request, Usuario usuario) {
        HttpSession currentSession = request.getSession(false);
        if (currentSession != null) {
            currentSession.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNombre", usuario.getRazonSocial());
        session.setAttribute("usuarioRuc", usuario.getRuc());
        session.setAttribute("usuarioEmail", usuario.getEmail());
        session.setAttribute("usuario", usuario.getEmail());
        session.setAttribute("usuarioPerfil", usuario.getPerfil());
        session.setAttribute("usuarioNivelExperiencia", usuario.getNivelExperiencia());
        session.setAttribute("usuarioPreferencias", usuario.getPreferencias());

        String sessionId = request.changeSessionId();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        usuarioSesionRepositorio.registrarSesion(usuario.getId(), sessionId, request.getRemoteAddr(), request.getHeader("User-Agent"), now);
        usuarioRepositorio.actualizarUltimoAcceso(usuario.getId(), now);
        CsrfUtil.setToken(session);
    }

    public boolean validarYRefrescarSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        Integer usuarioId = obtenerUsuarioId(session);
        if (usuarioId == null) {
            return false;
        }

        String sessionId = session.getId();
        if (!usuarioSesionRepositorio.esSesionActiva(sessionId, usuarioId)) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignored) {
            }
            return false;
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        usuarioSesionRepositorio.actualizarUltimoAcceso(sessionId);
        usuarioRepositorio.actualizarUltimoAcceso(usuarioId, now);
        return true;
    }

    public void cerrarSesionActual(HttpServletRequest request, String motivo) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }

        Integer usuarioId = obtenerUsuarioId(session);
        String sessionId = session.getId();
        usuarioSesionRepositorio.cerrarSesion(sessionId, motivo != null ? motivo : "LOGOUT");
        if (usuarioId != null) {
            usuarioRepositorio.actualizarUltimoAcceso(usuarioId, new Timestamp(System.currentTimeMillis()));
        }

        try {
            session.invalidate();
        } catch (IllegalStateException ignored) {
        }
    }

    public boolean cerrarOtrasSesiones(HttpServletRequest request, String motivo) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Integer usuarioId = obtenerUsuarioId(session);
        if (usuarioId == null) {
            return false;
        }
        return usuarioSesionRepositorio.cerrarOtrasSesiones(usuarioId, session.getId(), motivo != null ? motivo : "CIERRE_MANUAL");
    }

    public void cerrarTodasLasSesiones(Integer usuarioId, String motivo) {
        if (usuarioId == null) {
            return;
        }
        usuarioSesionRepositorio.cerrarOtrasSesiones(usuarioId, null, motivo != null ? motivo : "REINICIO_CREDENCIALES");
    }

    public List<UsuarioSesion> listarSesionesRecientes(int usuarioId, String sessionIdActual) {
        List<UsuarioSesion> sesiones = usuarioSesionRepositorio.listarPorUsuario(usuarioId, sessionIdActual, 5);
        return sesiones != null ? sesiones : Collections.emptyList();
    }

    public UsuarioSesion obtenerSesionActual(int usuarioId, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        String sessionId = session.getId();
        UsuarioSesion sesion = usuarioSesionRepositorio.obtenerSesionActual(sessionId, usuarioId);
        if (sesion != null) {
            sesion.setActual(true);
        }
        return sesion;
    }

    private Integer obtenerUsuarioId(HttpSession session) {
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
            try {
                return Integer.parseInt(((String) value).trim());
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
