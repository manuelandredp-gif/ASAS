package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class AdminCatalogoController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping({"/api/admin/catalogos", "/api/admin/hs"})
    public ResponseEntity<?> listCatalogos() {
        try {
            List<Map<String, Object>> codes = adminDAO.listAllHsCodes();
            return ResponseEntity.ok(codes);
        } catch (Exception e) {
            LoggerUtil.error("Error al listar catalogos HS", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping({"/api/admin/catalogos", "/api/admin/hs"})
    public ResponseEntity<?> createCatalogo(@RequestBody Map<String, Object> body) {
        try {
            String codigo = (String) body.get("codigo");
            String descripcionEs = (String) body.get("descripcionEs");
            BigDecimal adValorem = new BigDecimal(body.get("adValorem").toString());
            BigDecimal igv = new BigDecimal(body.get("igv").toString());
            BigDecimal ipm = body.get("ipm") != null ? new BigDecimal(body.get("ipm").toString()) : new BigDecimal("2.0");
            BigDecimal isc = body.get("isc") != null ? new BigDecimal(body.get("isc").toString()) : new BigDecimal("0.0");
            boolean requiereVuce = (Boolean) body.get("requiereVuce");
            String entidadVuce = (String) body.get("entidadVuce");
            boolean tlcChina = (Boolean) body.get("tlcChina");

            boolean ok = adminDAO.createHsCode(codigo, descripcionEs, adValorem, igv, ipm, isc, requiereVuce, entidadVuce, tlcChina);
            if (ok) {
                adminDAO.registrarAuditoria(1, "CREAR_HS_CODE", "catalogos", "Código arancelario creado: " + codigo, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al crear HS code", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar el código arancelario."));
    }

    @PutMapping({"/api/admin/catalogos/{id}", "/api/admin/hs/{id}"})
    public ResponseEntity<?> updateCatalogo(@PathVariable int id, @RequestBody Map<String, Object> body) {
        try {
            String codigo = (String) body.get("codigo");
            String descripcionEs = (String) body.get("descripcionEs");
            BigDecimal adValorem = new BigDecimal(body.get("adValorem").toString());
            BigDecimal igv = new BigDecimal(body.get("igv").toString());
            BigDecimal ipm = body.get("ipm") != null ? new BigDecimal(body.get("ipm").toString()) : new BigDecimal("2.0");
            BigDecimal isc = body.get("isc") != null ? new BigDecimal(body.get("isc").toString()) : new BigDecimal("0.0");
            boolean requiereVuce = (Boolean) body.get("requiereVuce");
            String entidadVuce = (String) body.get("entidadVuce");
            boolean tlcChina = (Boolean) body.get("tlcChina");

            boolean ok = adminDAO.updateHsCode(id, codigo, descripcionEs, adValorem, igv, ipm, isc, requiereVuce, entidadVuce, tlcChina);
            if (ok) {
                adminDAO.registrarAuditoria(1, "MODIFICAR_HS_CODE", "catalogos", "Código arancelario modificado ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar HS code " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el código arancelario."));
    }

    @DeleteMapping({"/api/admin/catalogos/{id}", "/api/admin/hs/{id}"})
    public ResponseEntity<?> deleteCatalogo(@PathVariable int id) {
        try {
            boolean ok = adminDAO.deleteHsCode(id);
            if (ok) {
                adminDAO.registrarAuditoria(1, "ELIMINAR_HS_CODE", "catalogos", "Código arancelario eliminado ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al eliminar HS code " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar el código arancelario."));
    }

    @PatchMapping({"/api/admin/catalogos/{id}/estado", "/api/admin/hs/{id}/estado"})
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestBody Map<String, Object> body) {
        Boolean activo = (Boolean) body.get("activo");
        if (activo == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo activo es requerido."));
        }
        try {
            boolean ok = adminDAO.updateHsCodeVuceStatus(id, activo);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al cambiar estado arancelario " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el estado arancelario."));
    }
}
