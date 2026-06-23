package com.importease.proyecto.service;

import com.importease.proyecto.dto.ActividadCuentaDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EventoUsuarioServicio {
    public void registrar(Integer usuarioId, String sessionId, String evento, String modulo, String entidadTipo, String entidadId, String detalleJson, String ip, String userAgent) {
        String sql = "INSERT INTO eventos_usuario (usuario_id, session_id, evento, modulo, entidad_tipo, entidad_id, detalle, ip_hash, user_agent_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) ps.setInt(1, usuarioId);
            else ps.setNull(1, java.sql.Types.INTEGER);
            ps.setString(2, truncate(sessionId, 128));
            ps.setString(3, truncate(evento, 80));
            ps.setString(4, truncate(modulo, 80));
            ps.setString(5, truncate(entidadTipo, 80));
            ps.setString(6, truncate(entidadId, 80));
            ps.setString(7, (detalleJson == null || detalleJson.isBlank()) ? "{}" : detalleJson);
            ps.setString(8, FuenteEventoServicio.hash(ip));
            ps.setString(9, FuenteEventoServicio.hash(userAgent));
            ps.executeUpdate();
        } catch (Exception e) {
            LoggerUtil.warn("No se pudo registrar eventos_usuario: " + e.getMessage());
        }
    }

    public List<ActividadCuentaDTO> listarRecientesPorUsuario(int usuarioId, int limit) {
        List<ActividadCuentaDTO> lista = new ArrayList<>();
        String sql = "SELECT fecha_evento, evento, modulo, detalle FROM eventos_usuario WHERE usuario_id = ? ORDER BY fecha_evento DESC LIMIT ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ActividadCuentaDTO dto = new ActividadCuentaDTO();
                    java.sql.Timestamp fecha = rs.getTimestamp("fecha_evento");
                    dto.setFecha(fecha != null ? new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(fecha) : "No disponible");
                    String evento = rs.getString("evento");
                    String modulo = rs.getString("modulo");
                    String detalle = rs.getString("detalle");
                    dto.setTitulo(humanizarEvento(evento));
                    dto.setModulo(normalizarModulo(modulo));
                    dto.setDetalle(truncarTexto(detalle, 150));
                    dto.setTipo(evento);
                    lista.add(dto);
                }
            }
        } catch (Exception e) {
            LoggerUtil.warn("No se pudieron listar eventos_usuario para la cuenta: " + e.getMessage());
        }
        return lista;
    }

    private String humanizarEvento(String evento) {
        if (evento == null || evento.isBlank()) {
            return "Actividad registrada";
        }
        String lower = evento.trim().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
        StringBuilder out = new StringBuilder(lower.length());
        boolean capitalize = true;
        for (char ch : lower.toCharArray()) {
            if (Character.isWhitespace(ch)) {
                out.append(ch);
                capitalize = true;
            } else {
                out.append(capitalize ? Character.toUpperCase(ch) : ch);
                capitalize = false;
            }
        }
        return out.toString();
    }

    private String normalizarModulo(String modulo) {
        if (modulo == null || modulo.isBlank()) {
            return "General";
        }
        String text = modulo.trim().replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private String truncarTexto(String value, int max) {
        if (value == null || value.isBlank()) {
            return "Sin detalle";
        }
        String trimmed = value.trim();
        return trimmed.length() > max ? trimmed.substring(0, max - 1) + "…" : trimmed;
    }

    private String truncate(String value, int max) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }
}
