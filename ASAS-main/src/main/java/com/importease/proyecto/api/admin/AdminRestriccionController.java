package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminRestriccionController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping("/restricciones")
    public ResponseEntity<?> listRestrictions() {
        try {
            List<Map<String, Object>> res = adminDAO.listRestrictions();
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            LoggerUtil.error("Error al listar restricciones", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/restricciones")
    public ResponseEntity<?> createRestriction(@RequestBody Map<String, Object> body) {
        try {
            String entidad = (String) body.get("entidad");
            String hsCode = (String) body.get("hsCode");
            String palabraClave = (String) body.get("palabraClave");
            String tipoRegla = (String) body.get("tipoRegla");
            String descripcion = (String) body.get("descripcion");

            boolean ok = adminDAO.createRestriction(entidad, hsCode, palabraClave, tipoRegla, descripcion);
            if (ok) {
                adminDAO.registrarAuditoria(1, "CREAR_RESTRICCION", "restricciones", "Restricción creada para HS: " + hsCode, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al crear restriccion", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo crear la restricción."));
    }

    @PutMapping("/restricciones/{id}")
    public ResponseEntity<?> updateRestriction(@PathVariable int id, @RequestBody Map<String, Object> body) {
        try {
            String entidad = (String) body.get("entidad");
            String hsCode = (String) body.get("hsCode");
            String tipoRegla = (String) body.get("tipoRegla");
            String descripcion = (String) body.get("descripcion");

            boolean ok = adminDAO.updateRestriction(id, entidad, hsCode, tipoRegla, descripcion);
            if (ok) {
                adminDAO.registrarAuditoria(1, "MODIFICAR_RESTRICCION", "restricciones", "Restricción modificada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar restriccion " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la restricción."));
    }

    @DeleteMapping("/restricciones/{id}")
    public ResponseEntity<?> deleteRestriction(@PathVariable int id) {
        try {
            boolean ok = adminDAO.deleteRestriction(id);
            if (ok) {
                adminDAO.registrarAuditoria(1, "ELIMINAR_RESTRICCION", "restricciones", "Restricción eliminada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al eliminar restriccion " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la restricción."));
    }

    @PatchMapping("/restricciones/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestBody Map<String, Object> body) {
        Boolean activo = (Boolean) body.get("activo");
        if (activo == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo activo es requerido."));
        }
        try {
            boolean ok = adminDAO.updateRestrictionStatus(id, activo);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al cambiar estado de restriccion " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el estado."));
    }
}
