package com.importease.proyecto.api.admin;

import com.importease.proyecto.repository.AdminDAO;
import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class AdminDashboardController {

    private final AdminDAO adminDAO = AdminDAO.getInstance();

    @GetMapping("/api/admin/dashboard")
    public ResponseEntity<?> getDashboard() {
        try {
            Map<String, Object> stats = adminDAO.getDashboardStats();
            return ResponseEntity.ok(Map.of("success", true, "data", stats));
        } catch (Exception e) {
            LoggerUtil.error("Error fetching dashboard stats", e);
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error al obtener estadísticas del dashboard."));
        }
    }

    @GetMapping("/api/admin/sistema/health")
    public ResponseEntity<?> getHealth() {
        // Devuelve únicamente información segura y permitida
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/api/admin/sistema/ping")
    public ResponseEntity<String> ping() {
        // Devuelve únicamente información segura y permitida
        return ResponseEntity.ok("pong");
    }

    @GetMapping("/api/admin/sistema/alertas")
    public ResponseEntity<?> getAlertas() {
        // Devuelve una lista básica de alertas regulatorias u operativas
        return ResponseEntity.ok(List.of());
    }
}
