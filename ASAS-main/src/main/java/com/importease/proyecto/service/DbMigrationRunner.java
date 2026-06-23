package com.importease.proyecto.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DbMigrationRunner {

    public static void run() {
        LoggerUtil.info("Iniciando ejecutor de migraciones de base de datos DbMigrationRunner...");
        
        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
        } catch (Exception e) {
            try {
                conn = ConexionDB.obtenerConexionSecundaria();
            } catch (Exception ex) {
                LoggerUtil.error("No se pudo obtener conexión para ejecutar migraciones", ex);
                return;
            }
        }

        try (Connection con = conn) {
            // 1. Crear la tabla contenido_web si no existe
            String sqlContenidoWeb = "CREATE TABLE IF NOT EXISTS contenido_web (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "tipo VARCHAR(50) NOT NULL," +
                    "titulo VARCHAR(255) NOT NULL," +
                    "contenido TEXT NOT NULL," +
                    "categoria VARCHAR(100)," +
                    "publicado BOOLEAN DEFAULT FALSE," +
                    "orden INT DEFAULT 0," +
                    "fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "fecha_publicacion TIMESTAMP NULL," +
                    "creado_por VARCHAR(100)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
            
            try (Statement stmt = con.createStatement()) {
                stmt.executeUpdate(sqlContenidoWeb);
                LoggerUtil.info("Tabla 'contenido_web' verificada/creada con éxito.");
            }

            // 2. Agregar columna observacion a documentos_importacion si no existe
            boolean colExists = false;
            try (ResultSet rs = con.getMetaData().getColumns(null, null, "documentos_importacion", "observacion")) {
                if (rs.next()) {
                    colExists = true;
                }
            }

            if (!colExists) {
                String sqlAlterDocs = "ALTER TABLE documentos_importacion ADD COLUMN observacion VARCHAR(500) DEFAULT ''";
                try (Statement stmt = con.createStatement()) {
                    stmt.executeUpdate(sqlAlterDocs);
                    LoggerUtil.info("Columna 'observacion' agregada con éxito a 'documentos_importacion'.");
                }
            } else {
                LoggerUtil.info("La columna 'observacion' ya existe en 'documentos_importacion'.");
            }

            // 3. Sembrar datos iniciales (Seed data) en contenido_web si está vacía
            boolean isEmpty = true;
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM contenido_web");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    isEmpty = false;
                }
            }

            if (isEmpty) {
                LoggerUtil.info("Sembrando contenido inicial en 'contenido_web'...");
                
                String insertSql = "INSERT INTO contenido_web (tipo, titulo, contenido, categoria, publicado, orden, creado_por) VALUES (?, ?, ?, ?, TRUE, ?, 'SYSTEM')";
                
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    int orden = 1;

                    // Sembrar FAQs de ayuda.jsp
                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Por dónde empiezo si nunca he importado?");
                    ps.setString(3, "Empieza por Nueva Importación. Ahí ImportEase te guía paso a paso para definir el producto, revisar restricciones, calcular costos y ver el resultado final.");
                    ps.setString(4, "importacion");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Qué hace ImportEase exactamente?");
                    ps.setString(3, "Te acompaña en la importación con información clara, ayuda contextual, cálculo referencial y seguimiento del expediente. No reemplaza la normativa oficial.");
                    ps.setString(4, "importacion");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Qué documentos básicos necesito?");
                    ps.setString(3, "Como base suele haber factura comercial, packing list y documento de transporte (BL o AWB). Si el producto está regulado, también pueden aplicar certificados o permisos.");
                    ps.setString(4, "documentos");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Qué pasa si me falta un documento?");
                    ps.setString(3, "El sistema te mostrará qué falta y te sugerirá el siguiente paso. Revisa el expediente y completa el documento antes de avanzar al cierre.");
                    ps.setString(4, "documentos");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Cuándo pago impuestos?");
                    ps.setString(3, "Normalmente al nacionalizar la mercancía o regularizar la operación. El monto depende de la base de cálculo, la partida y los tributos aplicables.");
                    ps.setString(4, "tributos");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿De qué depende el costo final?");
                    ps.setString(3, "Depende del FOB, el transporte, el seguro, los tributos y los posibles permisos o gastos logísticos. ImportEase te ayuda con una estimación referencial.");
                    ps.setString(4, "tributos");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Cómo sé si mi producto tiene restricciones?");
                    ps.setString(3, "Revisa la partida arancelaria y luego valida si hay entidades como DIGEMID, DIGESA, SENASA, MTC o PRODUCE. La ayuda contextual te orienta sobre el siguiente paso.");
                    ps.setString(4, "restricciones");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Qué hago si requiere permiso?");
                    ps.setString(3, "No compres ni embarques primero. Confirma la entidad competente, revisa la VUCE si aplica y completa la autorización antes de seguir.");
                    ps.setString(4, "restricciones");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Puedo cambiar mis datos de cuenta?");
                    ps.setString(3, "Sí. En Mi Cuenta puedes revisar tu perfil y ajustar la información visible para tus importaciones.");
                    ps.setString(4, "cuenta");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Dónde veo mi perfil y empresa?");
                    ps.setString(3, "En Mi Cuenta se muestra tu perfil, empresa, tipo de usuario y datos básicos para el seguimiento de tus expedientes.");
                    ps.setString(4, "cuenta");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Cómo protege ImportEase mi información?");
                    ps.setString(3, "La plataforma trabaja con sesión autenticada, validación CSRF y controles de acceso. Aun así, mantén buenas prácticas de seguridad con tus credenciales.");
                    ps.setString(4, "seguridad");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "FAQ");
                    ps.setString(2, "¿Qué hago si sospecho un acceso indebido?");
                    ps.setString(3, "Cierra sesión de inmediato, cambia tu acceso cuando esté disponible y contacta soporte administrativo con el canal configurado por tu organización.");
                    ps.setString(4, "seguridad");
                    ps.setInt(5, orden++);
                    ps.addBatch();


                    // Sembrar Glosario
                    orden = 1;
                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "FOB");
                    ps.setString(3, "Free On Board. Es el precio del producto puesto a bordo del buque, sin sumar flete ni seguro internacional.");
                    ps.setString(4, "Incoterm");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "CIF");
                    ps.setString(3, "Costo, Seguro y Flete. Incluye el valor del producto más el transporte internacional y el seguro.");
                    ps.setString(4, "Incoterm");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "DAM");
                    ps.setString(3, "Declaración Aduanera de Mercancías. Es la declaración formal que se presenta para despachar e importar.");
                    ps.setString(4, "Documento");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "SUNAT");
                    ps.setString(3, "La autoridad tributaria y aduanera que controla el ingreso de mercancías, tributos y cumplimiento formal.");
                    ps.setString(4, "Entidad");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "VUCE");
                    ps.setString(3, "Ventanilla Única de Comercio Exterior. Centraliza permisos, vistos buenos y trámites vinculados a comercio exterior.");
                    ps.setString(4, "Entidad");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "IGV");
                    ps.setString(3, "Impuesto General a las Ventas aplicado a la importación. Suele formar parte del costo final de nacionalizar.");
                    ps.setString(4, "Tributo");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "IPM");
                    ps.setString(3, "Impuesto de Promoción Municipal. Se incorpora en la liquidación cuando corresponde y forma parte de la carga tributaria.");
                    ps.setString(4, "Tributo");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "Ad Valorem");
                    ps.setString(3, "Arancel que se calcula según la partida arancelaria y puede variar por tipo de producto, origen o beneficio aplicable.");
                    ps.setString(4, "Tributo");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "Canal Verde");
                    ps.setString(3, "Canal de control que suele permitir levante automático cuando no se requieren revisiones adicionales.");
                    ps.setString(4, "Control");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "Canal Naranja");
                    ps.setString(3, "Canal de control donde la aduana revisa documentos antes de autorizar el levante.");
                    ps.setString(4, "Control");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    ps.setString(1, "GLOSARIO");
                    ps.setString(2, "Canal Rojo");
                    ps.setString(3, "Canal de control que normalmente implica revisión documental y reconocimiento físico de la mercancía.");
                    ps.setString(4, "Control");
                    ps.setInt(5, orden++);
                    ps.addBatch();

                    // Sembrar Guía inicial
                    ps.setString(1, "GUIA");
                    ps.setString(2, "Guía Rápida del Importador");
                    ps.setString(3, "1. Investigue su mercado y determine la viabilidad.\n2. Encuentre un proveedor confiable y solicite muestras.\n3. Defina los términos Incoterms (FOB o CIF).\n4. Organice el flete y seguro con agentes autorizados.\n5. Tenga listos todos los documentos para el despacho aduanero.");
                    ps.setString(4, "General");
                    ps.setInt(5, 1);
                    ps.addBatch();

                    ps.executeBatch();
                    LoggerUtil.info("Sembrado inicial de contenido web completado con éxito.");
                }
            }

        } catch (SQLException e) {
            LoggerUtil.error("Error ejecutando DDL/seeding de base de datos en DbMigrationRunner", e);
        }
    }
}
