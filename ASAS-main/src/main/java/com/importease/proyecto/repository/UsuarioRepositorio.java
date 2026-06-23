package com.importease.proyecto.repository;

import com.importease.proyecto.config.SpringContextHolder;
import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.model.jpa.UsuarioEntity;
import com.importease.proyecto.repository.jpa.UsuarioJpaRepositorio;
import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de base de datos para la entidad de Usuario.
 * No contiene lógica de hashing ni validación de negocio.
 */
public class UsuarioRepositorio implements IUsuarioRepositorio {

    private static final String USER_COLUMNS = "id, ruc, razon_social, email, password_hash, buen_contribuyente, perfil, estado_cuenta, fecha_registro, ultimo_acceso, ultima_actualizacion_password, ruc_validado, fuente_ruc, fecha_validacion_ruc, estado_ruc, condicion_ruc, ruc_confianza, nivel_experiencia, preferencias, onboarding_visto, fecha_onboarding_visto";

    public boolean crearUsuario(Usuario usuario) {
        if (guardarConJpa(usuario)) {
            return true;
        }

        String sql = "INSERT INTO usuarios (ruc, razon_social, email, password_hash, buen_contribuyente, perfil, estado_cuenta, ultima_actualizacion_password, ruc_validado, fuente_ruc, fecha_validacion_ruc, estado_ruc, condicion_ruc, ruc_confianza, nivel_experiencia, preferencias, onboarding_visto, fecha_onboarding_visto) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setUsuarioBase(ps, usuario);
            ps.setString(7, safeEstadoCuenta(usuario.getEstadoCuenta()));
            ps.setTimestamp(8, usuario.getUltimaActualizacionPassword());
            ps.setBoolean(9, usuario.isRucValidado());
            ps.setString(10, usuario.getFuenteRuc());
            ps.setTimestamp(11, usuario.getFechaValidacionRuc());
            ps.setString(12, usuario.getEstadoRuc());
            ps.setString(13, usuario.getCondicionRuc());
            ps.setBigDecimal(14, BigDecimal.valueOf(usuario.getRucConfianza()));
            ps.setString(15, usuario.getNivelExperiencia());
            ps.setString(16, usuario.getPreferencias());
            ps.setBoolean(17, usuario.isOnboardingVisto());
            ps.setTimestamp(18, usuario.getFechaOnboardingVisto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.warn("Columnas RUC v3.1 no disponibles al crear usuario; usando insert legacy: " + e.getMessage());
            return crearUsuarioLegacy(usuario);
        }
    }

    private boolean crearUsuarioLegacy(Usuario usuario) {
        String sql = "INSERT INTO usuarios (ruc, razon_social, email, password_hash, buen_contribuyente, perfil) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setUsuarioBase(ps, usuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al crear usuario", e);
            return false;
        }
    }

    private boolean guardarConJpa(Usuario usuario) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo == null) return false;
        try {
            UsuarioEntity entity = toEntity(usuario);
            // El password ya viene hashed desde la capa de servicio
            UsuarioEntity saved = repo.save(entity);
            if (saved.getId() != null) usuario.setId(saved.getId());
            return true;
        } catch (Exception e) {
            LoggerUtil.warn("Fallo guardando usuario con JPA, se aplicara fallback JDBC: " + e.getMessage());
            return false;
        }
    }

    private void setUsuarioBase(PreparedStatement ps, Usuario usuario) throws SQLException {
        ps.setString(1, usuario.getRuc());
        ps.setString(2, usuario.getRazonSocial());
        ps.setString(3, usuario.getEmail());
        // El password ya viene hashed desde la capa de servicio
        ps.setString(4, usuario.getPasswordHash());
        ps.setBoolean(5, usuario.isBuenContribuyente());
        ps.setString(6, usuario.getPerfil());
    }

    public Usuario buscarPorRuc(String ruc) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> result = repo.findByRuc(ruc);
                if (result.isPresent()) return toModel(result.get());
            } catch (Exception e) {
                LoggerUtil.warn("Fallo buscarPorRuc con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "SELECT " + USER_COLUMNS + " FROM usuarios WHERE ruc = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ruc);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearUsuario(rs);
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener usuario por RUC", e);
        }
        return null;
    }

    public Usuario buscarPorId(int id) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> result = repo.findById(id);
                if (result.isPresent()) return toModel(result.get());
            } catch (Exception e) {
                LoggerUtil.warn("Fallo buscarPorId con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "SELECT " + USER_COLUMNS + " FROM usuarios WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearUsuario(rs);
        } catch (SQLException e) {
            LoggerUtil.error("Error al obtener usuario por ID", e);
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> result = repo.findByEmail(email);
                if (result.isPresent()) return toModel(result.get());
            } catch (Exception e) {
                LoggerUtil.warn("Fallo buscarPorEmail con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "SELECT " + USER_COLUMNS + " FROM usuarios WHERE email = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearUsuario(rs);
        } catch (SQLException e) {
            LoggerUtil.error("Error al buscar usuario por email", e);
        }
        return null;
    }

    public List<Usuario> listarUsuarios() {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                List<Usuario> usuarios = new ArrayList<>();
                for (UsuarioEntity entity : repo.findTop100ByOrderByFechaRegistroDesc()) {
                    usuarios.add(toModel(entity));
                }
                return usuarios;
            } catch (Exception e) {
                LoggerUtil.warn("Fallo listarUsuarios con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT " + USER_COLUMNS + " FROM usuarios ORDER BY fecha_registro DESC LIMIT 100";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearUsuario(rs));
        } catch (SQLException e) {
            LoggerUtil.error("Error al listar usuarios", e);
        }
        return lista;
    }

    public boolean actualizarPassword(String email, String hashedPassword) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findByEmail(email);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setPasswordHash(hashedPassword);
                    entity.setUltimaActualizacionPassword(new java.sql.Timestamp(System.currentTimeMillis()));
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarPassword con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET password_hash = ?, ultima_actualizacion_password = CURRENT_TIMESTAMP WHERE email = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar password", e);
            return false;
        }
    }

    public boolean actualizarPasswordPorId(int id, String hashedPassword) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(id);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setPasswordHash(hashedPassword);
                    entity.setUltimaActualizacionPassword(new java.sql.Timestamp(System.currentTimeMillis()));
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarPasswordPorId con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET password_hash = ?, ultima_actualizacion_password = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar password por ID", e);
            return false;
        }
    }

    public boolean actualizarPerfilBasico(int id, String razonSocial, String email) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(id);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setRazonSocial(razonSocial);
                    entity.setEmail(email);
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarPerfilBasico con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET razon_social = ?, email = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, razonSocial);
            ps.setString(2, email);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar perfil basico", e);
            return false;
        }
    }

    public boolean actualizarUltimoAcceso(int id, java.sql.Timestamp timestamp) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(id);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setUltimoAcceso(timestamp);
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarUltimoAcceso con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET ultimo_acceso = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, timestamp);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar ultimo acceso", e);
            return false;
        }
    }

    public boolean actualizarExperienciaYPreferencias(int id, String nivel, String preferencias) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(id);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setNivelExperiencia(nivel);
                    entity.setPreferencias(preferencias);
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarExperienciaYPreferencias con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET nivel_experiencia = ?, preferencias = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nivel);
            ps.setString(2, preferencias);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar experiencia y preferencias", e);
            return false;
        }
    }

    public boolean obtenerOnboardingVisto(int usuarioId) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(usuarioId);
                if (maybe.isPresent()) {
                    return Boolean.TRUE.equals(maybe.get().getOnboardingVisto());
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo obtenerOnboardingVisto con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "SELECT onboarding_visto FROM usuarios WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("onboarding_visto");
            }
        } catch (SQLException e) {
            LoggerUtil.warn("No se pudo leer onboarding_visto; se asumira false: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarOnboardingVisto(int usuarioId, boolean visto, java.sql.Timestamp fechaActual) {
        UsuarioJpaRepositorio repo = getJpaRepo();
        if (repo != null) {
            try {
                Optional<UsuarioEntity> maybe = repo.findById(usuarioId);
                if (maybe.isPresent()) {
                    UsuarioEntity entity = maybe.get();
                    entity.setOnboardingVisto(visto);
                    entity.setFechaOnboardingVisto(visto ? fechaActual : null);
                    repo.save(entity);
                    return true;
                }
            } catch (Exception e) {
                LoggerUtil.warn("Fallo actualizarOnboardingVisto con JPA, fallback JDBC: " + e.getMessage());
            }
        }

        String sql = "UPDATE usuarios SET onboarding_visto = ?, fecha_onboarding_visto = ? WHERE id = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, visto);
            ps.setTimestamp(2, visto ? fechaActual : null);
            ps.setInt(3, usuarioId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LoggerUtil.error("Error al actualizar onboarding_visto", e);
            return false;
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setRuc(rs.getString("ruc"));
        u.setRazonSocial(rs.getString("razon_social"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setBuenContribuyente(rs.getBoolean("buen_contribuyente"));
        u.setPerfil(rs.getString("perfil"));
        if (hasColumn(rs, "estado_cuenta")) u.setEstadoCuenta(rs.getString("estado_cuenta"));
        u.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        u.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
        if (hasColumn(rs, "ultima_actualizacion_password")) u.setUltimaActualizacionPassword(rs.getTimestamp("ultima_actualizacion_password"));
        if (hasColumn(rs, "ruc_validado")) u.setRucValidado(rs.getBoolean("ruc_validado"));
        if (hasColumn(rs, "fuente_ruc")) u.setFuenteRuc(rs.getString("fuente_ruc"));
        if (hasColumn(rs, "fecha_validacion_ruc")) u.setFechaValidacionRuc(rs.getTimestamp("fecha_validacion_ruc"));
        if (hasColumn(rs, "estado_ruc")) u.setEstadoRuc(rs.getString("estado_ruc"));
        if (hasColumn(rs, "condicion_ruc")) u.setCondicionRuc(rs.getString("condicion_ruc"));
        if (hasColumn(rs, "ruc_confianza")) u.setRucConfianza(rs.getDouble("ruc_confianza"));
        if (hasColumn(rs, "nivel_experiencia")) u.setNivelExperiencia(rs.getString("nivel_experiencia"));
        if (hasColumn(rs, "preferencias")) u.setPreferencias(rs.getString("preferencias"));
        if (hasColumn(rs, "onboarding_visto")) u.setOnboardingVisto(rs.getBoolean("onboarding_visto"));
        if (hasColumn(rs, "fecha_onboarding_visto")) u.setFechaOnboardingVisto(rs.getTimestamp("fecha_onboarding_visto"));
        return u;
    }

    private boolean hasColumn(ResultSet rs, String name) {
        try {
            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                if (name.equalsIgnoreCase(meta.getColumnLabel(i))) return true;
            }
        } catch (SQLException ignored) {
        }
        return false;
    }

    private UsuarioJpaRepositorio getJpaRepo() {
        return SpringContextHolder.getBeanOrNull(UsuarioJpaRepositorio.class);
    }

    private UsuarioEntity toEntity(Usuario model) {
        UsuarioEntity entity = new UsuarioEntity();
        if (model.getId() > 0) entity.setId(model.getId());
        entity.setRuc(model.getRuc());
        entity.setRazonSocial(model.getRazonSocial());
        entity.setEmail(model.getEmail());
        entity.setPerfil(model.getPerfil());
        entity.setEstadoCuenta(safeEstadoCuenta(model.getEstadoCuenta()));
        entity.setBuenContribuyente(model.isBuenContribuyente());
        entity.setFechaRegistro(model.getFechaRegistro());
        entity.setUltimoAcceso(model.getUltimoAcceso());
        entity.setUltimaActualizacionPassword(model.getUltimaActualizacionPassword());
        entity.setRucValidado(model.isRucValidado());
        entity.setFuenteRuc(model.getFuenteRuc());
        entity.setFechaValidacionRuc(model.getFechaValidacionRuc());
        entity.setEstadoRuc(model.getEstadoRuc());
        entity.setCondicionRuc(model.getCondicionRuc());
        entity.setRucConfianza(BigDecimal.valueOf(model.getRucConfianza()));
        entity.setNivelExperiencia(model.getNivelExperiencia());
        entity.setPreferencias(model.getPreferencias());
        entity.setOnboardingVisto(model.isOnboardingVisto());
        entity.setFechaOnboardingVisto(model.getFechaOnboardingVisto());
        if (model.getPasswordHash() != null) {
            entity.setPasswordHash(model.getPasswordHash());
        }
        return entity;
    }

    private Usuario toModel(UsuarioEntity entity) {
        Usuario u = new Usuario();
        u.setId(entity.getId() == null ? 0 : entity.getId());
        u.setRuc(entity.getRuc());
        u.setRazonSocial(entity.getRazonSocial());
        u.setEmail(entity.getEmail());
        u.setPasswordHash(entity.getPasswordHash());
        u.setBuenContribuyente(Boolean.TRUE.equals(entity.getBuenContribuyente()));
        u.setPerfil(entity.getPerfil());
        u.setEstadoCuenta(entity.getEstadoCuenta());
        u.setFechaRegistro(entity.getFechaRegistro());
        u.setUltimoAcceso(entity.getUltimoAcceso());
        u.setUltimaActualizacionPassword(entity.getUltimaActualizacionPassword());
        u.setRucValidado(Boolean.TRUE.equals(entity.getRucValidado()));
        u.setFuenteRuc(entity.getFuenteRuc());
        u.setFechaValidacionRuc(entity.getFechaValidacionRuc());
        u.setEstadoRuc(entity.getEstadoRuc());
        u.setCondicionRuc(entity.getCondicionRuc());
        if (entity.getRucConfianza() != null) u.setRucConfianza(entity.getRucConfianza().doubleValue());
        u.setNivelExperiencia(entity.getNivelExperiencia());
        u.setPreferencias(entity.getPreferencias());
        u.setOnboardingVisto(Boolean.TRUE.equals(entity.getOnboardingVisto()));
        u.setFechaOnboardingVisto(entity.getFechaOnboardingVisto());
        return u;
    }

    private String safeEstadoCuenta(String estadoCuenta) {
        return (estadoCuenta == null || estadoCuenta.isBlank()) ? "ACTIVA" : estadoCuenta.trim().toUpperCase(java.util.Locale.ROOT);
    }
}

