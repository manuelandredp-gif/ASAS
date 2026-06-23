package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/contenido")
public class AdminContenidoController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    // -------------------------------------------------------------
    // FAQS
    // -------------------------------------------------------------
    @GetMapping("/faqs")
    public ResponseEntity<?> getFaqs() {
        try {
            List<Map<String, Object>> list = adminDAO.getContenidoPorTipo("FAQ");
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener FAQs", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/faqs")
    public ResponseEntity<?> createFaq(@RequestBody Map<String, Object> body) {
        try {
            String pregunta = (String) body.get("titulo");
            if (pregunta == null) pregunta = (String) body.get("pregunta");
            String respuesta = (String) body.get("contenido");
            if (respuesta == null) respuesta = (String) body.get("respuesta");
            String categoria = (String) body.get("categoria");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.createContenido("FAQ", pregunta, respuesta, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "CREAR_FAQ", "contenido", "FAQ creada: " + pregunta, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al crear FAQ", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo crear la FAQ."));
    }

    @PutMapping("/faqs/{id}")
    public ResponseEntity<?> updateFaq(@PathVariable int id, @RequestBody Map<String, Object> body) {
        try {
            String pregunta = (String) body.get("titulo");
            if (pregunta == null) pregunta = (String) body.get("pregunta");
            String respuesta = (String) body.get("contenido");
            if (respuesta == null) respuesta = (String) body.get("respuesta");
            String categoria = (String) body.get("categoria");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.updateContenido(id, pregunta, respuesta, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "MODIFICAR_FAQ", "contenido", "FAQ modificada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar FAQ " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la FAQ."));
    }

    @PatchMapping("/faqs/{id}/estado")
    public ResponseEntity<?> cambiarEstadoFaq(@PathVariable int id, @RequestBody Map<String, Object> body) {
        Boolean activo = (Boolean) body.get("activo");
        if (activo == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo activo es requerido."));
        }
        try {
            boolean ok = adminDAO.setPublicadoContenido(id, activo);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al cambiar estado de FAQ " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el estado de la FAQ."));
    }

    @DeleteMapping("/faqs/{id}")
    public ResponseEntity<?> deleteFaq(@PathVariable int id) {
        try {
            boolean ok = adminDAO.deleteContenido(id);
            if (ok) {
                adminDAO.registrarAuditoria(1, "ELIMINAR_FAQ", "contenido", "FAQ eliminada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al eliminar FAQ " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la FAQ."));
    }

    // -------------------------------------------------------------
    // GUIAS
    // -------------------------------------------------------------
    @GetMapping("/guias")
    public ResponseEntity<?> getGuias() {
        try {
            List<Map<String, Object>> list = adminDAO.getContenidoPorTipo("GUIA");
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener guías", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/guias")
    public ResponseEntity<?> createGuia(@RequestBody Map<String, Object> body) {
        try {
            String titulo = (String) body.get("titulo");
            String contenido = (String) body.get("contenido");
            String categoria = (String) body.get("categoria");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.createContenido("GUIA", titulo, contenido, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "CREAR_GUIA", "contenido", "Guía creada: " + titulo, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al crear guía", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo crear la guía."));
    }

    @PutMapping("/guias/{id}")
    public ResponseEntity<?> updateGuia(@PathVariable int id, @RequestBody Map<String, Object> body) {
        try {
            String titulo = (String) body.get("titulo");
            String contenido = (String) body.get("contenido");
            String categoria = (String) body.get("categoria");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.updateContenido(id, titulo, contenido, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "MODIFICAR_GUIA", "contenido", "Guía modificada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar guía " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la guía."));
    }

    @PatchMapping("/guias/{id}/publicar")
    public ResponseEntity<?> publicarGuia(@PathVariable int id, @RequestBody Map<String, Object> body) {
        Boolean publicado = (Boolean) body.get("publicado");
        if (publicado == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo publicado es requerido."));
        }
        try {
            boolean ok = adminDAO.setPublicadoContenido(id, publicado);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al publicar guía " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo cambiar el estado de publicación."));
    }

    @DeleteMapping("/guias/{id}")
    public ResponseEntity<?> deleteGuia(@PathVariable int id) {
        try {
            boolean ok = adminDAO.deleteContenido(id);
            if (ok) {
                adminDAO.registrarAuditoria(1, "ELIMINAR_GUIA", "contenido", "Guía eliminada ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al eliminar guía " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la guía."));
    }

    // -------------------------------------------------------------
    // GLOSARIO
    // -------------------------------------------------------------
    @GetMapping("/glosario")
    public ResponseEntity<?> getGlosario() {
        try {
            List<Map<String, Object>> list = adminDAO.getContenidoPorTipo("GLOSARIO");
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener glosario", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/glosario")
    public ResponseEntity<?> createGlosario(@RequestBody Map<String, Object> body) {
        try {
            String termino = (String) body.get("titulo");
            if (termino == null) termino = (String) body.get("termino");
            String definicion = (String) body.get("contenido");
            if (definicion == null) definicion = (String) body.get("definicion");
            String categoria = (String) body.get("categoria");
            if (categoria == null) categoria = (String) body.get("fuente");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.createContenido("GLOSARIO", termino, definicion, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "CREAR_GLOSARIO", "contenido", "Término glosario creado: " + termino, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al crear glosario", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo crear el glosario."));
    }

    @PutMapping("/glosario/{id}")
    public ResponseEntity<?> updateGlosario(@PathVariable int id, @RequestBody Map<String, Object> body) {
        try {
            String termino = (String) body.get("titulo");
            if (termino == null) termino = (String) body.get("termino");
            String definicion = (String) body.get("contenido");
            if (definicion == null) definicion = (String) body.get("definicion");
            String categoria = (String) body.get("categoria");
            if (categoria == null) categoria = (String) body.get("fuente");
            boolean publicado = body.get("publicado") != null ? (Boolean) body.get("publicado") : true;
            int orden = body.get("orden") != null ? ((Number) body.get("orden")).intValue() : 0;

            boolean ok = adminDAO.updateContenido(id, termino, definicion, categoria, publicado, orden);
            if (ok) {
                adminDAO.registrarAuditoria(1, "MODIFICAR_GLOSARIO", "contenido", "Término glosario modificado ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar glosario " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el glosario."));
    }

    @DeleteMapping("/glosario/{id}")
    public ResponseEntity<?> deleteGlosario(@PathVariable int id) {
        try {
            boolean ok = adminDAO.deleteContenido(id);
            if (ok) {
                adminDAO.registrarAuditoria(1, "ELIMINAR_GLOSARIO", "contenido", "Término glosario eliminado ID: " + id, "127.0.0.1");
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al eliminar glosario " + id, e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar el glosario."));
    }
}
