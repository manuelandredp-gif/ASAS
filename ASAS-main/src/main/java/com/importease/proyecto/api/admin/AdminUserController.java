package com.importease.proyecto.api.admin;

import com.importease.proyecto.model.Usuario;
import com.importease.proyecto.model.UsuarioDTO;
import com.importease.proyecto.model.UsuarioSesion;
import com.importease.proyecto.service.LoggerUtil;
import com.importease.proyecto.service.UsuarioServicio;
import com.importease.proyecto.service.login.SesionServicio;
import com.importease.proyecto.service.login.HashContrasenaServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/usuarios")
public class AdminUserController {

    private final UsuarioServicio usuarioServicio = new UsuarioServicio();
    private final SesionServicio sesionServicio = new SesionServicio();

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listUsers() {
        List<Usuario> usuarios = usuarioServicio.listarTodos();
        List<UsuarioDTO> dtos = usuarios.stream()
                .map(UsuarioDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> getUser(@PathVariable Integer id) {
        Usuario u = usuarioServicio.obtenerPorId(id);
        if (u == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new UsuarioDTO(u));
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody Usuario nuevo) {
        if (nuevo.getPerfil() == null || nuevo.getPerfil().isBlank()) {
            nuevo.setPerfil("IMPORTADOR_ESTANDAR");
        }
        StringBuilder out = new StringBuilder();
        boolean ok = usuarioServicio.registrarUsuario(nuevo, out);
        if (ok) {
            Usuario u = usuarioServicio.obtenerPorEmail(nuevo.getEmail());
            if (u != null) {
                return ResponseEntity.ok(u);
            }
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().body(Map.of("error", out.toString()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Integer id, @RequestBody Usuario details) {
        Usuario u = usuarioServicio.obtenerPorId(id);
        if (u == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            String name = details.getRazonSocial() != null ? details.getRazonSocial() : details.getEmail();
            String status = details.getEstadoCuenta() != null ? details.getEstadoCuenta() : "ACTIVA";
            boolean ok = com.importease.proyecto.repository.AdminDAO.getInstance().updateUser(id, name, details.getEmail(), details.getRuc(), details.getPerfil(), status);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al actualizar usuario admin", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el usuario"));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        if (estado == null || estado.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El campo estado es requerido"));
        }
        try {
            boolean ok = com.importease.proyecto.repository.AdminDAO.getInstance().updateUserStatus(id, estado);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al cambiar estado de usuario", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "No se pudo cambiar el estado"));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Integer id) {
        Usuario u = usuarioServicio.obtenerPorId(id);
        if (u == null) {
            return ResponseEntity.notFound().build();
        }
        
        try {
            String defaultHashed = new HashContrasenaServicio().hash("Demo1234!");
            boolean ok = com.importease.proyecto.repository.AdminDAO.getInstance().resetUserPassword(id, defaultHashed);
            if (ok) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Contraseña restablecida a Demo1234!"));
            }
        } catch (Exception e) {
            LoggerUtil.error("Error al restablecer contraseña", e);
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Error al restablecer contraseña"));
    }

    @GetMapping("/{id}/sesiones")
    public ResponseEntity<List<UsuarioSesion>> listSessions(@PathVariable Integer id) {
        List<UsuarioSesion> sesiones = sesionServicio.listarSesionesRecientes(id, null);
        return ResponseEntity.ok(sesiones);
    }

    @GetMapping("/{id}/actividad")
    public ResponseEntity<?> getUserActividad(@PathVariable Integer id) {
        try {
            List<Map<String, Object>> events = com.importease.proyecto.repository.AdminDAO.getInstance().getUserActividad(id);
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            LoggerUtil.error("Error al obtener auditoria del usuario", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<?> asignarRoles(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        // En esta base arancelaria simplificada, los roles son de simulación
        return ResponseEntity.ok(Map.of("success", true));
    }
}
