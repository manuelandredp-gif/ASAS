package com.importease.proyecto.api.admin;

import com.importease.proyecto.model.Importacion;
import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.repository.ImportacionRepositorio;
import com.importease.proyecto.repository.UsuarioRepositorio;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.PdfServicio;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/expedientes")
public class AdminExpedienteController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();
    private final ImportacionRepositorio importacionRepositorio = new ImportacionRepositorio();
    private final UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio();

    @GetMapping
    public ResponseEntity<?> listAllExpedientes() {
        try {
            List<Map<String, Object>> importaciones = adminDAO.listAllImportations();
            return ResponseEntity.ok(importaciones);
        } catch (Exception e) {
            LoggerUtil.error("Error al listar expedientes para admin", e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getExpediente(@PathVariable int id) {
        try {
            Importacion imp = adminDAO.buscarImportacionPorId(id);
            if (imp == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(imp);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener expediente " + id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        if (estado == null || estado.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo estado es requerido."));
        }
        try {
            boolean ok = adminDAO.updateImportStatus(id, estado.toUpperCase());
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar estado del expediente " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el estado."));
    }

    @PostMapping("/{id}/observaciones")
    public ResponseEntity<?> agregarObservacion(@PathVariable int id, @RequestBody Map<String, String> body) {
        String obs = body.get("observacion");
        if (obs == null || obs.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo observacion es requerido."));
        }
        try {
            boolean ok = adminDAO.agregarObservacionExpediente(id, obs);
            if (ok) {
                // Registrar también la auditoría
                adminDAO.registrarAuditoria(1, "REGISTRAR_OBSERVACION", "expedientes", "Observación agregada al expediente " + id + ": " + obs, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al agregar observacion al expediente " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar la observacion."));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<?> getHistorial(@PathVariable int id) {
        try {
            List<Map<String, Object>> list = adminDAO.getHistorialExpediente(id);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener historial del expediente " + id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable int id) {
        try {
            Importacion imp = adminDAO.buscarImportacionPorId(id);
            if (imp == null) {
                return ResponseEntity.notFound().build();
            }
            com.importease.proyecto.model.Usuario u = usuarioRepositorio.buscarPorId(imp.getUsuarioId());
            String razonSocial = (u != null) ? u.getRazonSocial() : "ADMIN";
            String ruc = (u != null) ? u.getRuc() : "ADMIN";

            byte[] pdfBytes = new PdfServicio().generarPdfDam(imp, razonSocial, ruc);
            String fileName = "PRE_DAM_" + (imp.getNumeroDam() != null ? imp.getNumeroDam() : "EXP_" + imp.getId()) + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setContentLength(pdfBytes.length);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            LoggerUtil.error("Error generating import PDF for admin", e);
            return ResponseEntity.status(500).build();
        }
    }
}
