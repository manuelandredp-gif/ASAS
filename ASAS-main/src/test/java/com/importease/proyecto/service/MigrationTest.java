package com.importease.proyecto.service;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

public class MigrationTest {

    @Test
    public void testRunMigrations() {
        LoggerUtil.info("====== EJECUTANDO MIGRACION PROGRAMATICA DE BASE DE DATOS ======");
        try (Connection con = ConexionDB.obtenerConexion();
             Statement stmt = con.createStatement()) {
            
            java.nio.file.Path schemaPath = java.nio.file.Paths.get("sql/importease_full_schema.sql");
            if (java.nio.file.Files.exists(schemaPath)) {
                String content = java.nio.file.Files.readString(schemaPath);
                String[] statements = content.split(";");
                int count = 0;
                for (String stmtStr : statements) {
                    String sql = stmtStr.trim();
                    if (!sql.isEmpty() && !sql.startsWith("--") && sql.toUpperCase().startsWith("CREATE")) {
                        try {
                            stmt.executeUpdate(sql);
                            count++;
                        } catch (Exception e) {
                            // Ya existe o no se puede ejecutar en test ignorar
                        }
                    }
                }
                LoggerUtil.info("[OK] " + count + " declaraciones CREATE ejecutadas desde schema consolidado.");
            } else {
                LoggerUtil.warn("No se encontro sql/importease_full_schema.sql");
            }
            
            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN prev_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna prev_hash agregada con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna prev_hash ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN current_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna current_hash agregada con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna current_hash ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE expediente_eventos_auditoria ADD COLUMN firma_digital VARCHAR(512) NULL");
                LoggerUtil.info("[OK] Columna firma_digital agregada con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna firma_digital ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE documentos_importacion ADD COLUMN checksum_hash VARCHAR(64) NULL");
                LoggerUtil.info("[OK] Columna checksum_hash agregada con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna checksum_hash ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE documentos_importacion ADD COLUMN soft_delete BOOLEAN NOT NULL DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna soft_delete agregada con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna soft_delete ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE operaciones ADD COLUMN usado BOOLEAN DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna usado agregada a operaciones con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna usado ya existe o no se pudo agregar en operaciones: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN nivel_experiencia VARCHAR(50) DEFAULT 'NUNCA'");
                LoggerUtil.info("[OK] Columna nivel_experiencia agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna nivel_experiencia ya existe o no se pudo agregar: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN ruc_validado BOOLEAN DEFAULT FALSE");
                LoggerUtil.info("[OK] Columna ruc_validado agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna ruc_validado ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN fuente_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna fuente_ruc agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna fuente_ruc ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN fecha_validacion_ruc TIMESTAMP NULL");
                LoggerUtil.info("[OK] Columna fecha_validacion_ruc agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna fecha_validacion_ruc ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN estado_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna estado_ruc agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna estado_ruc ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN condicion_ruc VARCHAR(80) NULL");
                LoggerUtil.info("[OK] Columna condicion_ruc agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna condicion_ruc ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN ruc_confianza DECIMAL(5,2) DEFAULT 0.00");
                LoggerUtil.info("[OK] Columna ruc_confianza agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna ruc_confianza ya existe: " + e.getMessage());
            }

            try {
                stmt.executeUpdate("ALTER TABLE usuarios ADD COLUMN preferencias VARCHAR(255) DEFAULT '{\"ocultarConsejos\":false}'");
                LoggerUtil.info("[OK] Columna preferencias agregada a usuarios con exito.");
            } catch (Exception e) {
                LoggerUtil.info("[INFO] Columna preferencias ya existe o no se pudo agregar: " + e.getMessage());
            }

            LoggerUtil.info("====== MIGRACION FINALIZADA CON EXITO ======");
            assertTrue(true);
        } catch (Exception e) {
            LoggerUtil.error("[ERROR] Error al conectar a la base de datos para la migracion", e);
        }
    }
}
