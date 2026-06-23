package com.importease.proyecto.config;

import com.importease.proyecto.service.ConexionDB;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.Statement;

@Component
@Order(1)
public class DbMigrationRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        ejecutarMigraciones();
    }

    public static void ejecutarMigraciones() {
        LoggerUtil.info("====== INICIANDO MIGRACIONES AUTOMATICAS DE BASE DE DATOS ======");
        try (Connection con = ConexionDB.obtenerConexion();
             Statement stmt = con.createStatement()) {

            try {
                stmt.executeUpdate("ALTER TABLE hs_codes ADD COLUMN ipm DECIMAL(5,2) DEFAULT 0.00 AFTER igv");
                LoggerUtil.info("[OK] Columna 'ipm' agregada a 'hs_codes'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'ipm' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE hs_codes ADD COLUMN antidumping BOOLEAN DEFAULT FALSE AFTER entidad_vuce");
                LoggerUtil.info("[OK] Columna 'antidumping' agregada a 'hs_codes'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'antidumping' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE hs_codes ADD COLUMN restricciones TEXT NULL AFTER antidumping");
                LoggerUtil.info("[OK] Columna 'restricciones' agregada a 'hs_codes'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'restricciones' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE hs_codes ADD COLUMN prohibiciones TEXT NULL AFTER restricciones");
                LoggerUtil.info("[OK] Columna 'prohibiciones' agregada a 'hs_codes'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'prohibiciones' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN prev_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna 'prev_hash' agregada a 'expediente_eventos_auditoria'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'prev_hash' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN current_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna 'current_hash' agregada a 'expediente_eventos_auditoria'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'current_hash' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN firma_digital VARCHAR(512) NULL");
                LoggerUtil.info("[OK] Columna 'firma_digital' agregada a 'expediente_eventos_auditoria'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'firma_digital' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE documentos_importacion ADD COLUMN checksum_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna 'checksum_hash' agregada a 'documentos_importacion'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'checksum_hash' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE documentos_importacion ADD COLUMN soft_delete BOOLEAN NOT NULL DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna 'soft_delete' agregada a 'documentos_importacion'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'soft_delete' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE operaciones ADD COLUMN usado BOOLEAN DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna 'usado' agregada a 'operaciones'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'usado' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN nivel_experiencia VARCHAR(50) DEFAULT 'NUNCA'");
                LoggerUtil.info("[OK] Columna 'nivel_experiencia' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'nivel_experiencia' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN ruc_validado BOOLEAN DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna 'ruc_validado' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'ruc_validado' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN fuente_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna 'fuente_ruc' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'fuente_ruc' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN fecha_validacion_ruc TIMESTAMP NULL");
                LoggerUtil.info("[OK] Columna 'fecha_validacion_ruc' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'fecha_validacion_ruc' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN estado_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna 'estado_ruc' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'estado_ruc' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN condicion_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna 'condicion_ruc' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'condicion_ruc' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN ruc_confianza DECIMAL(5,2) DEFAULT 0.00");
                LoggerUtil.info("[OK] Columna 'ruc_confianza' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'ruc_confianza' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN estado_cuenta VARCHAR(20) DEFAULT 'ACTIVA' AFTER perfil");
                LoggerUtil.info("[OK] Columna 'estado_cuenta' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'estado_cuenta' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN ultima_actualizacion_password TIMESTAMP NULL AFTER ultimo_acceso");
                LoggerUtil.info("[OK] Columna 'ultima_actualizacion_password' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'ultima_actualizacion_password' ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN preferencias VARCHAR(255) DEFAULT '{\"ocultarConsejos\":false}'");
                LoggerUtil.info("[OK] Columna 'preferencias' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'preferencias' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN onboarding_visto BOOLEAN NOT NULL DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna 'onboarding_visto' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'onboarding_visto' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN fecha_onboarding_visto TIMESTAMP NULL");
                LoggerUtil.info("[OK] Columna 'fecha_onboarding_visto' agregada a 'usuarios'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna 'fecha_onboarding_visto' ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS usuario_sesiones (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "usuario_id INT NOT NULL, " +
                        "session_id VARCHAR(128) NOT NULL UNIQUE, " +
                        "ip_origen VARCHAR(64) NULL, " +
                        "user_agent VARCHAR(512) NULL, " +
                        "dispositivo VARCHAR(120) NULL, " +
                        "navegador VARCHAR(80) NULL, " +
                        "sistema_operativo VARCHAR(80) NULL, " +
                        "activo BOOLEAN NOT NULL DEFAULT TRUE, " +
                        "fecha_inicio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "ultimo_acceso TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "fecha_cierre TIMESTAMP NULL, " +
                        "motivo_cierre VARCHAR(120) NULL, " +
                        "INDEX idx_usuario_sesion_usuario (usuario_id), " +
                        "INDEX idx_usuario_sesion_activo (activo)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                LoggerUtil.info("[OK] Tabla 'usuario_sesiones' verificada/creada.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Tabla 'usuario_sesiones' ya existe o no se pudo crear: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("UPDATE usuarios SET password_hash = '$2a$12$XuRhW5aJUvG1tQOKyO8IAeDidxcqcvYFAjS7XklcZEsVGfVuSZmCS', estado_cuenta = 'ACTIVA', ultima_actualizacion_password = CURRENT_TIMESTAMP WHERE email = 'importador.demo@importease.local'");
                LoggerUtil.info("[OK] Contrasena del usuario demo actualizada a 'Demo1234!'.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] No se pudo actualizar contrasena demo: " + e.getMessage());
            }

            LoggerUtil.info("====== MIGRACIONES DE BASE DE DATOS FINALIZADAS CON EXITO ======");
        } catch (Exception e) {
            LoggerUtil.error("[ERROR] Fallo al ejecutar las migraciones automaticas de base de datos", e);
        }
    }
}
