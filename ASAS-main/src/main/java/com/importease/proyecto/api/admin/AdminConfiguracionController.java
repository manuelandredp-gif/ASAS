package com.importease.proyecto.api.admin;

import com.importease.proyecto.service.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/configuracion")
public class AdminConfiguracionController {

    private static final Map<String, Object> configStore = new HashMap<>();

    static {
        configStore.put("apiUrl", "http://localhost:8082/Importease");
        configStore.put("sessionTimeout", 30);
        configStore.put("maxFileSize", 10485760L); // 10MB
        configStore.put("mensajeLegal", "ImportEase es una plataforma informativa de orientación regulada por SUNAT/MINCETUR.");
        configStore.put("modoMantenimiento", false);
        configStore.put("auditarEscritura", true);
        configStore.put("forzarPasswordComplejo", true);
        configStore.put("parametros", Map.of("smtp_host", "smtp.importease.com", "smtp_port", "587"));
    }

    @GetMapping
    public ResponseEntity<?> getConfiguracion() {
        return ResponseEntity.ok(Map.of("success", true, "data", configStore));
    }

    @PutMapping
    public ResponseEntity<?> actualizarConfiguracion(@RequestBody Map<String, Object> body) {
        configStore.putAll(body);
        LoggerUtil.info("Configuración del sistema actualizada por el Administrador.");
        return ResponseEntity.ok(Map.of("success", true));
    }
}
