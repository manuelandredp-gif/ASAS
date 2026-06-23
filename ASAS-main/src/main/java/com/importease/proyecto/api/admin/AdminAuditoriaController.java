package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/auditoria")
public class AdminAuditoriaController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping
    public ResponseEntity<?> listAudits() {
        try {
            List<Map<String, Object>> logs = adminDAO.listAllAuditLogs();
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener bitacoras de auditoria", e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAuditDetail(@PathVariable int id) {
        try {
            Map<String, Object> log = adminDAO.getAuditDetail(id);
            if (log != null) {
                return ResponseEntity.ok(log);
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener detalle de auditoria " + id, e);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarAudits() {
        try {
            List<Map<String, Object>> logs = adminDAO.listAllAuditLogs();
            StringBuilder csv = new StringBuilder("ID,Usuario ID,Accion,Modulo,Detalle,IP Origen,Fecha Evento\n");
            for (Map<String, Object> log : logs) {
                csv.append(log.get("id")).append(",")
                   .append(log.get("usuarioId")).append(",")
                   .append("\"").append(log.get("accion")).append("\",")
                   .append("\"").append(log.get("modulo")).append("\",")
                   .append("\"").append(log.get("detalle") != null ? log.get("detalle").toString().replace("\"", "\"\"") : "").append("\",")
                   .append(log.get("ipOrigen")).append(",")
                   .append(log.get("fechaCreacion")).append("\n");
            }
            byte[] csvBytes = csv.toString().getBytes(StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "auditoria_export.csv");
            return new ResponseEntity<>(csvBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            LoggerUtil.error("Error al exportar auditoria", e);
            return ResponseEntity.status(500).build();
        }
    }
}
