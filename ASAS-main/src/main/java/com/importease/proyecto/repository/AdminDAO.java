package com.importease.proyecto.repository;

import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminDAO {

    private static AdminDAO instance;

    private AdminDAO() {}

    public static synchronized AdminDAO getInstance() {
        if (instance == null) {
            instance = new AdminDAO();
        }
        return instance;
    }

    // -------------------------------------------------------------
    // DASHBOARD STATS
    // -------------------------------------------------------------
    public Map<String, Object> getDashboardStats() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        try (Connection con = ConexionDB.obtenerConexion()) {
            // Count total users
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM usuarios");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalUsers", rs.getInt(1));
            }
            // Count total imports
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM operaciones");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalImports", rs.getInt(1));
            }
            // Count active alerts (docs pending or RED canal)
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM operaciones WHERE estado = 'PENDIENTE_DOCS' OR canal_asignado = 'ROJO'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalAlerts", rs.getInt(1));
            }
        }
        return stats;
    }

    // -------------------------------------------------------------
    // IMPORTACIONES
    // -------------------------------------------------------------
    public List<Map<String, Object>> listAllImportations() throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, usuario_id, producto_desc, hs_code, pais_origen, incoterm, fob, flete, seguro, cif, total_impuestos, canal_asignado, estado, numero_dam FROM operaciones ORDER BY id DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> imp = new HashMap<>();
                imp.put("id", rs.getInt("id"));
                imp.put("usuarioId", rs.getInt("usuario_id"));
                imp.put("productoDesc", com.importease.proyecto.service.NormalizadorUtil.repararTextoVisual(rs.getString("producto_desc")));
                imp.put("hsCode", rs.getString("hs_code"));
                imp.put("paisOrigen", rs.getString("pais_origen"));
                imp.put("incoterm", rs.getString("incoterm"));
                imp.put("valorFob", rs.getDouble("fob"));
                imp.put("flete", rs.getDouble("flete"));
                imp.put("seguro", rs.getDouble("seguro"));
                imp.put("valorCif", rs.getDouble("cif"));
                imp.put("totalImpuestos", rs.getDouble("total_impuestos"));
                imp.put("canalAsignado", rs.getString("canal_asignado"));
                imp.put("estado", rs.getString("estado"));
                imp.put("numeroDam", rs.getString("numero_dam"));
                list.add(imp);
            }
        }
        return list;
    }

    public boolean updateImportStatus(int id, String nuevoEstado) throws Exception {
        String sql = "UPDATE operaciones SET estado = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // DOCUMENTOS
    // -------------------------------------------------------------
    public List<Map<String, Object>> listAllDocuments(Integer importacionId) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, importacion_id, tipo_documento, ruta_archivo, estado_validacion, observacion FROM documentos_importacion WHERE soft_delete = FALSE";
        if (importacionId != null) {
            sql += " AND importacion_id = ?";
        }
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (importacionId != null) {
                ps.setInt(1, importacionId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> doc = new HashMap<>();
                    doc.put("id", rs.getInt("id"));
                    doc.put("importacionId", rs.getInt("importacion_id"));
                    doc.put("tipoDocumento", rs.getString("tipo_documento"));
                    doc.put("rutaArchivo", rs.getString("ruta_archivo"));
                    doc.put("estado", rs.getString("estado_validacion"));
                    doc.put("comentarios", rs.getString("observacion") != null ? rs.getString("observacion") : "");
                    list.add(doc);
                }
            }
        }
        return list;
    }

    public Map<String, String> getDocumentPathAndType(int id) throws Exception {
        String sql = "SELECT ruta_archivo, tipo_documento FROM documentos_importacion WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, String> res = new HashMap<>();
                    res.put("ruta", rs.getString("ruta_archivo"));
                    res.put("tipo", rs.getString("tipo_documento"));
                    return res;
                }
            }
        }
        return null;
    }

    public boolean updateDocumentStatus(int id, String estado, String comentarios) throws Exception {
        String sql = "UPDATE documentos_importacion SET estado_validacion = ?, observacion = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, comentarios != null ? comentarios : "");
            ps.setInt(3, id);
            
            if (ps.executeUpdate() > 0) {
                // Si hay comentarios, registrarlos en la bitácora de validaciones
                if (comentarios != null && !comentarios.isBlank()) {
                    int operacionId = 0;
                    try (PreparedStatement ps2 = con.prepareStatement("SELECT importacion_id FROM documentos_importacion WHERE id = ?")) {
                        ps2.setInt(1, id);
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            if (rs2.next()) operacionId = rs2.getInt(1);
                        }
                    }
                    if (operacionId > 0) {
                        try (PreparedStatement ps3 = con.prepareStatement("INSERT INTO expediente_validaciones (operacion_id, tipo_validacion, resultado, mensaje, usuario_id, created_at) VALUES (?, 'DOCUMENTO', ?, ?, 1, CURRENT_TIMESTAMP)")) {
                            ps3.setInt(1, operacionId);
                            ps3.setString(2, estado);
                            ps3.setString(3, comentarios);
                            ps3.executeUpdate();
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------
    // RESTRICCIONES
    // -------------------------------------------------------------
    public List<Map<String, Object>> listRestrictions() throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, codigo_entidad, capitulo_hs, partida_hs, palabra_clave, tipo_permiso, nivel_riesgo, mensaje_usuario, activo FROM reglas_restriccion ORDER BY id DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> r = new HashMap<>();
                r.put("id", rs.getInt("id"));
                r.put("hsCode", rs.getString("partida_hs"));
                r.put("entidad", rs.getString("codigo_entidad"));
                r.put("tipoRegla", rs.getString("tipo_permiso"));
                r.put("descripcion", rs.getString("mensaje_usuario"));
                r.put("requerido", rs.getBoolean("activo"));
                list.add(r);
            }
        }
        return list;
    }

    public boolean createRestriction(String entidad, String hsCode, String palabraClave, String tipoRegla, String descripcion) throws Exception {
        String sql = "INSERT INTO reglas_restriccion (codigo_entidad, capitulo_hs, partida_hs, palabra_clave, tipo_permiso, nivel_riesgo, mensaje_usuario, activo) VALUES (?, ?, ?, ?, ?, ?, ?, TRUE)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int cap = 0;
            if (hsCode != null && hsCode.length() >= 2) {
                try { cap = Integer.parseInt(hsCode.substring(0, 2)); } catch (Exception ignored) {}
            }
            ps.setString(1, entidad);
            ps.setInt(2, cap);
            ps.setString(3, hsCode);
            ps.setString(4, palabraClave != null ? palabraClave : "");
            ps.setString(5, tipoRegla);
            ps.setString(6, "ALTO");
            ps.setString(7, descripcion);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRestriction(int id, String entidad, String hsCode, String tipoRegla, String descripcion) throws Exception {
        String sql = "UPDATE reglas_restriccion SET codigo_entidad=?, partida_hs=?, tipo_permiso=?, mensaje_usuario=? WHERE id=?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, entidad);
            ps.setString(2, hsCode);
            ps.setString(3, tipoRegla);
            ps.setString(4, descripcion);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteRestriction(int id) throws Exception {
        String sql = "DELETE FROM reglas_restriccion WHERE id=?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // HS CODES
    // -------------------------------------------------------------
    public List<Map<String, Object>> listAllHsCodes() throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, codigo, descripcion_es, ad_valorem, igv, ipm, isc, requiere_vuce, entidad_vuce, tlc_china FROM hs_codes ORDER BY codigo";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> h = new HashMap<>();
                h.put("id", rs.getInt("id"));
                h.put("codigo", rs.getString("codigo"));
                h.put("descripcionEs", com.importease.proyecto.service.NormalizadorUtil.repararTextoVisual(rs.getString("descripcion_es")));
                h.put("adValorem", rs.getBigDecimal("ad_valorem"));
                h.put("igv", rs.getBigDecimal("igv"));
                h.put("ipm", rs.getBigDecimal("ipm"));
                h.put("isc", rs.getBigDecimal("isc"));
                h.put("requiereVuce", rs.getBoolean("requiere_vuce"));
                h.put("entidadVuce", rs.getString("entidad_vuce"));
                h.put("tlcChina", rs.getBoolean("tlc_china"));
                list.add(h);
            }
        }
        return list;
    }

    public boolean createHsCode(String codigo, String descripcionEs, BigDecimal adValorem, BigDecimal igv, BigDecimal ipm, BigDecimal isc, boolean requiereVuce, String entidadVuce, boolean tlcChina) throws Exception {
        String sql = "INSERT INTO hs_codes (codigo, descripcion_es, ad_valorem, igv, ipm, isc, requiere_vuce, entidad_vuce, tlc_china, fecha_actualizacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, descripcionEs);
            ps.setBigDecimal(3, adValorem);
            ps.setBigDecimal(4, igv);
            ps.setBigDecimal(5, ipm != null ? ipm : new BigDecimal("2.0"));
            ps.setBigDecimal(6, isc != null ? isc : new BigDecimal("0.0"));
            ps.setBoolean(7, requiereVuce);
            ps.setString(8, entidadVuce);
            ps.setBoolean(9, tlcChina);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateHsCode(int id, String codigo, String descripcionEs, BigDecimal adValorem, BigDecimal igv, BigDecimal ipm, BigDecimal isc, boolean requiereVuce, String entidadVuce, boolean tlcChina) throws Exception {
        String sql = "UPDATE hs_codes SET codigo=?, descripcion_es=?, ad_valorem=?, igv=?, ipm=?, isc=?, requiere_vuce=?, entidad_vuce=?, tlc_china=? WHERE id=?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, descripcionEs);
            ps.setBigDecimal(3, adValorem);
            ps.setBigDecimal(4, igv);
            ps.setBigDecimal(5, ipm != null ? ipm : new BigDecimal("2.0"));
            ps.setBigDecimal(6, isc != null ? isc : new BigDecimal("0.0"));
            ps.setBoolean(7, requiereVuce);
            ps.setString(8, entidadVuce);
            ps.setBoolean(9, tlcChina);
            ps.setInt(10, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteHsCode(int id) throws Exception {
        String sql = "DELETE FROM hs_codes WHERE id=?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // CONTENIDO WEB (FAQ, GUIA, GLOSARIO)
    // -------------------------------------------------------------
    public List<Map<String, Object>> getContenidoPorTipo(String tipo) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, tipo, titulo, contenido, categoria, publicado, orden, fecha_creacion, creado_por FROM contenido_web WHERE tipo = ? ORDER BY orden ASC, id DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getInt("id"));
                    item.put("tipo", rs.getString("tipo"));
                    item.put("titulo", rs.getString("titulo"));
                    item.put("contenido", rs.getString("contenido"));
                    item.put("categoria", rs.getString("categoria"));
                    item.put("publicado", rs.getBoolean("publicado"));
                    item.put("orden", rs.getInt("orden"));
                    item.put("fechaCreacion", rs.getTimestamp("fecha_creacion") != null ? rs.getTimestamp("fecha_creacion").toString() : "");
                    item.put("creadoPor", rs.getString("creado_por"));
                    
                    // Match property formats for FXML TableView
                    item.put("pregunta", rs.getString("titulo"));
                    item.put("respuesta", rs.getString("contenido"));
                    item.put("termino", rs.getString("titulo"));
                    item.put("definicion", rs.getString("contenido"));
                    
                    list.add(item);
                }
            }
        }
        return list;
    }

    public boolean createContenido(String tipo, String titulo, String contenido, String categoria, boolean publicado, int orden) throws Exception {
        String sql = "INSERT INTO contenido_web (tipo, titulo, contenido, categoria, publicado, orden, creado_por) VALUES (?, ?, ?, ?, ?, ?, 'ADMIN')";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, titulo);
            ps.setString(3, contenido);
            ps.setString(4, categoria);
            ps.setBoolean(5, publicado);
            ps.setInt(6, orden);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateContenido(int id, String titulo, String contenido, String categoria, boolean publicado, int orden) throws Exception {
        String sql = "UPDATE contenido_web SET titulo = ?, contenido = ?, categoria = ?, publicado = ?, orden = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, contenido);
            ps.setString(3, categoria);
            ps.setBoolean(4, publicado);
            ps.setInt(5, orden);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteContenido(int id) throws Exception {
        String sql = "DELETE FROM contenido_web WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean setPublicadoContenido(int id, boolean publicado) throws Exception {
        String sql = "UPDATE contenido_web SET publicado = ?, fecha_publicacion = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, publicado);
            ps.setTimestamp(2, publicado ? new Timestamp(System.currentTimeMillis()) : null);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // AUDITORÍA
    // -------------------------------------------------------------
    public List<Map<String, Object>> listAllAuditLogs() throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, usuario_id, accion, modulo, detalle, ip_origen, fecha_evento FROM auditoria_eventos ORDER BY fecha_evento DESC LIMIT 500";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> log = new HashMap<>();
                log.put("id", rs.getInt("id"));
                log.put("usuarioId", rs.getInt("usuario_id"));
                log.put("accion", rs.getString("accion"));
                log.put("modulo", rs.getString("modulo"));
                log.put("detalle", rs.getString("detalle"));
                log.put("ipOrigen", rs.getString("ip_origen"));
                log.put("fechaCreacion", rs.getTimestamp("fecha_evento") != null ? rs.getTimestamp("fecha_evento").toString() : "");
                list.add(log);
            }
        }
        return list;
    }

    public void registrarAuditoria(int usuarioId, String accion, String modulo, String detalle, String ipOrigen) {
        String sql = "INSERT INTO auditoria_eventos (usuario_id, accion, modulo, detalle, ip_origen, fecha_evento) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, accion);
            ps.setString(3, modulo);
            ps.setString(4, detalle);
            ps.setString(5, ipOrigen);
            ps.executeUpdate();
        } catch (Exception e) {
            LoggerUtil.error("Fallo al registrar evento de auditoria", e);
        }
    }

    // -------------------------------------------------------------
    // USER OPERATIONS
    // -------------------------------------------------------------
    public boolean updateUser(int id, String razonSocial, String email, String ruc, String perfil, String estadoCuenta) throws Exception {
        String sql = "UPDATE usuarios SET razon_social = ?, email = ?, ruc = ?, perfil = ?, estado_cuenta = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, razonSocial);
            ps.setString(2, email);
            ps.setString(3, ruc);
            ps.setString(4, perfil);
            ps.setString(5, estadoCuenta);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateUserStatus(int id, String estado) throws Exception {
        String sql = "UPDATE usuarios SET estado_cuenta = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.toUpperCase());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean resetUserPassword(int id, String defaultHashed) throws Exception {
        String sql = "UPDATE usuarios SET password_hash = ?, ultima_actualizacion_password = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, defaultHashed);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Map<String, Object>> getUserActividad(int id) throws Exception {
        List<Map<String, Object>> events = new ArrayList<>();
        String sql = "SELECT id, usuario_id, accion, modulo, detalle, ip_origen, fecha_evento FROM auditoria_eventos WHERE usuario_id = ? ORDER BY fecha_evento DESC LIMIT 100";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("id", rs.getInt("id"));
                    ev.put("usuarioId", rs.getInt("usuario_id"));
                    ev.put("accion", rs.getString("accion"));
                    ev.put("modulo", rs.getString("modulo"));
                    ev.put("detalle", rs.getString("detalle"));
                    ev.put("ipOrigen", rs.getString("ip_origen"));
                    ev.put("fechaCreacion", rs.getTimestamp("fecha_evento") != null ? rs.getTimestamp("fecha_evento").toString() : "");
                    events.add(ev);
                }
            }
        }
        return events;
    }

    // -------------------------------------------------------------
    // DOCUMENT OPERATIONS
    // -------------------------------------------------------------
    public Map<String, Object> getDocument(int id) throws Exception {
        String sql = "SELECT id, importacion_id, tipo_documento, ruta_archivo, estado_validacion, observacion FROM documentos_importacion WHERE id = ? AND soft_delete = FALSE";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> doc = new HashMap<>();
                    doc.put("id", rs.getInt("id"));
                    doc.put("importacionId", rs.getInt("importacion_id"));
                    doc.put("tipoDocumento", rs.getString("tipo_documento"));
                    doc.put("rutaArchivo", rs.getString("ruta_archivo"));
                    doc.put("estado", rs.getString("estado_validacion"));
                    doc.put("comentarios", rs.getString("observacion") != null ? rs.getString("observacion") : "");
                    return doc;
                }
            }
        }
        return null;
    }

    public boolean agregarComentarioDocumento(int id, String comentario) throws Exception {
        String sql = "UPDATE documentos_importacion SET observacion = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, comentario);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // EXPEDIENTE/IMPORTACION OPERATIONS
    // -------------------------------------------------------------
    public com.importease.proyecto.model.Importacion buscarImportacionPorId(int id) throws Exception {
        try (Connection con = ConexionDB.obtenerConexion()) {
            return new com.importease.proyecto.repository.ImportacionRepositorio().buscarPorId(con, id);
        }
    }

    public boolean agregarObservacionExpediente(int id, String obs) throws Exception {
        String sql = "INSERT INTO expediente_validaciones (operacion_id, tipo_validacion, resultado, mensaje, usuario_id, created_at) VALUES (?, 'EXPEDIENTE', 'OBSERVADO', ?, 1, CURRENT_TIMESTAMP)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, obs);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Map<String, Object>> getHistorialExpediente(int id) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, operacion_id, tipo_validacion, resultado, mensaje, created_at FROM expediente_validaciones WHERE operacion_id = ? ORDER BY created_at DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> h = new HashMap<>();
                    h.put("id", rs.getInt("id"));
                    h.put("operacionId", rs.getInt("operacion_id"));
                    h.put("tipoValidacion", rs.getString("tipo_validacion"));
                    h.put("resultado", rs.getString("resultado"));
                    h.put("mensaje", rs.getString("mensaje"));
                    h.put("createdAt", rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toString() : "");
                    list.add(h);
                }
            }
        }
        return list;
    }

    // -------------------------------------------------------------
    // RESTRICTION OPERATIONS
    // -------------------------------------------------------------
    public boolean updateRestrictionStatus(int id, boolean activo) throws Exception {
        String sql = "UPDATE reglas_restriccion SET activo = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // CATALOG OPERATIONS
    // -------------------------------------------------------------
    public boolean updateHsCodeVuceStatus(int id, boolean activo) throws Exception {
        String sql = "UPDATE hs_codes SET requiere_vuce = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------
    // AUDIT OPERATIONS
    // -------------------------------------------------------------
    public Map<String, Object> getAuditDetail(int id) throws Exception {
        String sql = "SELECT id, usuario_id, accion, modulo, detalle, ip_origen, fecha_evento FROM auditoria_eventos WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> log = new HashMap<>();
                    log.put("id", rs.getInt("id"));
                    log.put("usuarioId", rs.getInt("usuario_id"));
                    log.put("accion", rs.getString("accion"));
                    log.put("modulo", rs.getString("modulo"));
                    log.put("detalle", rs.getString("detalle"));
                    log.put("ipOrigen", rs.getString("ip_origen"));
                    log.put("fechaCreacion", rs.getTimestamp("fecha_evento") != null ? rs.getTimestamp("fecha_evento").toString() : "");
                    return log;
                }
            }
        }
        return null;
    }
}
