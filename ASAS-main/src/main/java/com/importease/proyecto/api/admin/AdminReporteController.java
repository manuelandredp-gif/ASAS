package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reportes")
public class AdminReporteController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping("/usuarios")
    public ResponseEntity<byte[]> exportarUsuarios() {
        try {
            // Simulamos reporte de usuarios
            String csv = "ID,Nombre,Email,Perfil,Estado\n1,Admin,admin@importease.com,admin,ACTIVA\n";
            return buildCsvResponse(csv.getBytes(StandardCharsets.UTF_8), "reporte_usuarios.csv");
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/expedientes")
    public ResponseEntity<byte[]> exportarExpedientes() {
        try {
            List<Map<String, Object>> imps = adminDAO.listAllImportations();
            StringBuilder csv = new StringBuilder("ID,Usuario ID,Producto,HS Code,Pais,Incoterm,FOB,Canal,Estado\n");
            for (Map<String, Object> imp : imps) {
                csv.append(imp.get("id")).append(",")
                   .append(imp.get("usuarioId")).append(",")
                   .append("\"").append(imp.get("productoDesc")).append("\",")
                   .append(imp.get("hsCode")).append(",")
                   .append(imp.get("paisOrigen")).append(",")
                   .append(imp.get("incoterm")).append(",")
                   .append(imp.get("valorFob")).append(",")
                   .append(imp.get("canalAsignado")).append(",")
                   .append(imp.get("estado")).append("\n");
            }
            return buildCsvResponse(csv.toString().getBytes(StandardCharsets.UTF_8), "reporte_expedientes.csv");
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/documentos")
    public ResponseEntity<byte[]> exportarDocumentos() {
        try {
            List<Map<String, Object>> docs = adminDAO.listAllDocuments(null);
            StringBuilder csv = new StringBuilder("ID,Importacion ID,Tipo Documento,Ruta,Estado\n");
            for (Map<String, Object> doc : docs) {
                csv.append(doc.get("id")).append(",")
                   .append(doc.get("importacionId")).append(",")
                   .append("\"").append(doc.get("tipoDocumento")).append("\",")
                   .append("\"").append(doc.get("rutaArchivo")).append("\",")
                   .append(doc.get("estado")).append("\n");
            }
            return buildCsvResponse(csv.toString().getBytes(StandardCharsets.UTF_8), "reporte_documentos.csv");
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/restricciones")
    public ResponseEntity<byte[]> exportarRestricciones() {
        try {
            List<Map<String, Object>> res = adminDAO.listRestrictions();
            StringBuilder csv = new StringBuilder("ID,HS Code,Entidad,Tipo Regla,Descripcion,Requerido\n");
            for (Map<String, Object> r : res) {
                csv.append(r.get("id")).append(",")
                   .append(r.get("hsCode")).append(",")
                   .append(r.get("entidad")).append(",")
                   .append(r.get("tipoRegla")).append(",")
                   .append("\"").append(r.get("descripcion") != null ? r.get("descripcion").toString().replace("\"", "\"\"") : "").append("\",")
                   .append(r.get("requerido")).append("\n");
            }
            return buildCsvResponse(csv.toString().getBytes(StandardCharsets.UTF_8), "reporte_restricciones.csv");
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/auditoria")
    public ResponseEntity<byte[]> exportarAuditoria() {
        try {
            List<Map<String, Object>> logs = adminDAO.listAllAuditLogs();
            StringBuilder csv = new StringBuilder("ID,Usuario ID,Accion,Modulo,Detalle,IP Origen,Fecha\n");
            for (Map<String, Object> log : logs) {
                csv.append(log.get("id")).append(",")
                   .append(log.get("usuarioId")).append(",")
                   .append("\"").append(log.get("accion")).append("\",")
                   .append("\"").append(log.get("modulo")).append("\",")
                   .append("\"").append(log.get("detalle") != null ? log.get("detalle").toString().replace("\"", "\"\"") : "").append("\",")
                   .append(log.get("ipOrigen")).append(",")
                   .append(log.get("fechaCreacion")).append("\n");
            }
            return buildCsvResponse(csv.toString().getBytes(StandardCharsets.UTF_8), "reporte_auditoria.csv");
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarConsolidado(@RequestParam(required = false, defaultValue = "csv") String formato) {
        // Por defecto exportamos expedientes consolidados
        return exportarExpedientes();
    }

    private ResponseEntity<byte[]> buildCsvResponse(byte[] data, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}
