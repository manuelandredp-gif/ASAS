package com.importease.proyecto.repository;

import com.importease.proyecto.model.UsuarioSesion;
import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UsuarioSesionRepositorio {

    public boolean registrarSesion(int usuarioId, String sessionId, String ipOrigen, String userAgent, Timestamp inicio) {
        String sql = "INSERT INTO usuario_sesiones (usuario_id, session_id, ip_origen, user_agent, dispositivo, navegador, sistema_operativo, activo, fecha_inicio, ultimo_acceso) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, TRUE, ?, ?)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, sessionId);
            ps.setString(3, safeValue(ipOrigen, 64));
            ps.setString(4, safeValue(userAgent, 512));
            ps.setString(5, detectarDispositivo(userAgent));
            ps.setString(6, detectarNavegador(userAgent));
            ps.setString(7, detectarSistemaOperativo(userAgent));
            ps.setTimestamp(8, inicio);
            ps.setTimestamp(9, inicio);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo registrar usuario_sesiones: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarUltimoAcceso(String sessionId) {
        String sql = "UPDATE usuario_sesiones SET ultimo_acceso = CURRENT_TIMESTAMP WHERE session_id = ? AND activo = TRUE";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo actualizar ultimo_acceso de usuario_sesiones: " + e.getMessage());
            return false;
        }
    }

    public boolean cerrarSesion(String sessionId, String motivo) {
        String sql = "UPDATE usuario_sesiones SET activo = FALSE, fecha_cierre = CURRENT_TIMESTAMP, motivo_cierre = ? WHERE session_id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, safeValue(motivo, 120));
            ps.setString(2, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo cerrar usuario_sesiones: " + e.getMessage());
            return false;
        }
    }

    public boolean cerrarOtrasSesiones(int usuarioId, String sessionIdActual, String motivo) {
        String sql;
        boolean excluirSesionActual = sessionIdActual != null && !sessionIdActual.isBlank();
        if (excluirSesionActual) {
            sql = "UPDATE usuario_sesiones SET activo = FALSE, fecha_cierre = CURRENT_TIMESTAMP, motivo_cierre = ? "
                    + "WHERE usuario_id = ? AND activo = TRUE AND session_id <> ?";
        } else {
            sql = "UPDATE usuario_sesiones SET activo = FALSE, fecha_cierre = CURRENT_TIMESTAMP, motivo_cierre = ? "
                    + "WHERE usuario_id = ? AND activo = TRUE";
        }
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, safeValue(motivo, 120));
            ps.setInt(2, usuarioId);
            if (excluirSesionActual) {
                ps.setString(3, sessionIdActual);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudieron cerrar otras sesiones: " + e.getMessage());
            return false;
        }
    }

    public boolean esSesionActiva(String sessionId, int usuarioId) {
        String sql = "SELECT COUNT(*) FROM usuario_sesiones WHERE session_id = ? AND usuario_id = ? AND activo = TRUE";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setInt(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo validar usuario_sesiones activa: " + e.getMessage());
            return true;
        }
    }

    public List<UsuarioSesion> listarPorUsuario(int usuarioId, String sessionIdActual, int limit) {
        List<UsuarioSesion> lista = new ArrayList<>();
        String sql = "SELECT id, usuario_id, session_id, ip_origen, user_agent, dispositivo, navegador, sistema_operativo, activo, fecha_inicio, ultimo_acceso, fecha_cierre, motivo_cierre "
                + "FROM usuario_sesiones WHERE usuario_id = ? ORDER BY COALESCE(ultimo_acceso, fecha_inicio) DESC LIMIT ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UsuarioSesion sesion = mapear(rs);
                    sesion.setActual(sessionIdActual != null && sessionIdActual.equals(rs.getString("session_id")));
                    lista.add(sesion);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudieron listar usuario_sesiones: " + e.getMessage());
        }
        return lista;
    }

    public UsuarioSesion obtenerSesionActual(String sessionId, int usuarioId) {
        String sql = "SELECT id, usuario_id, ip_origen, user_agent, dispositivo, navegador, sistema_operativo, activo, fecha_inicio, ultimo_acceso, fecha_cierre, motivo_cierre "
                + "FROM usuario_sesiones WHERE session_id = ? AND usuario_id = ? LIMIT 1";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setInt(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UsuarioSesion sesion = mapear(rs);
                    sesion.setActual(true);
                    return sesion;
                }
            }
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo obtener la sesion actual: " + e.getMessage());
        }
        return null;
    }

    private UsuarioSesion mapear(ResultSet rs) throws SQLException {
        UsuarioSesion sesion = new UsuarioSesion();
        sesion.setId(rs.getInt("id"));
        sesion.setUsuarioId(rs.getInt("usuario_id"));
        sesion.setIpOrigen(rs.getString("ip_origen"));
        sesion.setDispositivo(normalizar(rs.getString("dispositivo"), "Escritorio"));
        sesion.setNavegador(normalizar(rs.getString("navegador"), "Navegador"));
        sesion.setSistemaOperativo(normalizar(rs.getString("sistema_operativo"), "Sistema"));
        sesion.setActivo(rs.getBoolean("activo"));
        sesion.setFechaInicio(rs.getTimestamp("fecha_inicio"));
        sesion.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
        sesion.setFechaCierre(rs.getTimestamp("fecha_cierre"));
        sesion.setMotivoCierre(rs.getString("motivo_cierre"));
        return sesion;
    }

    private String safeValue(String value, int limit) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > limit ? trimmed.substring(0, limit) : trimmed;
    }

    private String normalizar(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    private String detectarDispositivo(String userAgent) {
        String ua = userAgent == null ? "" : userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "Móvil";
        }
        if (ua.contains("tablet") || ua.contains("ipad")) {
            return "Tableta";
        }
        return "Escritorio";
    }

    private String detectarNavegador(String userAgent) {
        String ua = userAgent == null ? "" : userAgent.toLowerCase();
        if (ua.contains("edg/")) return "Edge";
        if (ua.contains("chrome/")) return "Chrome";
        if (ua.contains("firefox/")) return "Firefox";
        if (ua.contains("safari/")) return "Safari";
        if (ua.contains("opr/") || ua.contains("opera")) return "Opera";
        return "Navegador";
    }

    private String detectarSistemaOperativo(String userAgent) {
        String ua = userAgent == null ? "" : userAgent.toLowerCase();
        if (ua.contains("windows")) return "Windows";
        if (ua.contains("android")) return "Android";
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) return "iOS";
        if (ua.contains("mac os") || ua.contains("macintosh")) return "macOS";
        if (ua.contains("linux")) return "Linux";
        return "Sistema";
    }
}
