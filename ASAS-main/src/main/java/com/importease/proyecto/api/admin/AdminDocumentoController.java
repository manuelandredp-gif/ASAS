package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/documentos")
public class AdminDocumentoController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping
    public ResponseEntity<?> listAllDocuments(@RequestParam(required = false) Integer importacionId) {
        try {
            List<Map<String, Object>> docs = adminDAO.listAllDocuments(importacionId);
            return ResponseEntity.ok(docs);
        } catch (Exception e) {
            LoggerUtil.error("Error al listar documentos para admin", e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDocument(@PathVariable int id) {
        try {
            Map<String, Object> doc = adminDAO.getDocument(id);
            if (doc != null) {
                return ResponseEntity.ok(doc);
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener documento " + id, e);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable int id) {
        try {
            Map<String, String> docInfo = adminDAO.getDocumentPathAndType(id);
            if (docInfo != null) {
                String relativePath = docInfo.get("ruta");
                String uploadDir = System.getenv("UPLOAD_DIR");
                if (uploadDir == null || uploadDir.trim().isEmpty()) {
                    uploadDir = System.getProperty("user.home") + File.separator + "importease_uploads";
                }
                File file = new File(uploadDir, relativePath);
                if (file.exists()) {
                    byte[] fileBytes = new byte[(int) file.length()];
                    try (FileInputStream fis = new FileInputStream(file)) {
                        fis.read(fileBytes);
                    }
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                    headers.setContentDispositionFormData("attachment", file.getName());
                    return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
                }
            }
        } catch (Exception e) {
            LoggerUtil.error("Error downloading document " + id, e);
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/aprobar")
    public ResponseEntity<?> aprobarDocumento(@PathVariable int id, @RequestBody(required = false) Map<String, String> body) {
        String comentario = body != null ? body.get("comentario") : "";
        try {
            boolean ok = adminDAO.updateDocumentStatus(id, "APROBADO", comentario);
            if (ok) {
                adminDAO.registrarAuditoria(1, "APROBAR_DOCUMENTO", "documentos", "Documento aprobado con ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al aprobar documento " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo aprobar el documento."));
    }

    @PatchMapping("/{id}/observar")
    public ResponseEntity<?> observarDocumento(@PathVariable int id, @RequestBody Map<String, String> body) {
        String comentario = body.get("comentario");
        try {
            boolean ok = adminDAO.updateDocumentStatus(id, "OBSERVADO", comentario);
            if (ok) {
                adminDAO.registrarAuditoria(1, "OBSERVAR_DOCUMENTO", "documentos", "Documento observado con ID: " + id + ". Detalle: " + comentario, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al observar documento " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo observar el documento."));
    }

    @PatchMapping("/{id}/rechazar")
    public ResponseEntity<?> rechazarDocumento(@PathVariable int id, @RequestBody Map<String, String> body) {
        String motivo = body.get("motivo");
        try {
            boolean ok = adminDAO.updateDocumentStatus(id, "RECHAZADO", motivo);
            if (ok) {
                adminDAO.registrarAuditoria(1, "RECHAZAR_DOCUMENTO", "documentos", "Documento rechazado con ID: " + id + ". Motivo: " + motivo, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al rechazar documento " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo rechazar el documento."));
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<?> agregarComentario(@PathVariable int id, @RequestBody Map<String, String> body) {
        String comentario = body.get("comentario");
        if (comentario == null || comentario.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo comentario es requerido."));
        }
        try {
            boolean ok = adminDAO.agregarComentarioDocumento(id, comentario);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al guardar comentario del documento " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo guardar el comentario."));
    }
}
