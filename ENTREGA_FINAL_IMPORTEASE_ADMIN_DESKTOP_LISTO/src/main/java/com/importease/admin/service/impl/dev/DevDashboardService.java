package com.importease.admin.service.impl.dev;

import com.importease.admin.service.DashboardService;
import java.util.List;
import java.util.Map;

public final class DevDashboardService implements DashboardService {
    @Override
    public String getDashboardStats() throws Exception {
        List<Map<String, String>> usuarios = MockDatabase.getRawList("usuarios");
        List<Map<String, String>> expedientes = MockDatabase.getRawList("expedientes");
        List<Map<String, String>> documentos = MockDatabase.getRawList("documentos");
        List<Map<String, String>> auditoria = MockDatabase.getRawList("auditoria");

        long usuariosActivos = usuarios == null ? 0 : usuarios.stream()
                .filter(u -> "ACTIVO".equalsIgnoreCase(u.get("estado")))
                .count();

        long expedientesAbiertos = expedientes == null ? 0 : expedientes.stream()
                .filter(e -> !"APROBADO".equalsIgnoreCase(e.get("estado")) && !"RECHAZADO".equalsIgnoreCase(e.get("estado")))
                .count();

        long documentosPendientes = documentos == null ? 0 : documentos.stream()
                .filter(d -> "OBSERVADO".equalsIgnoreCase(d.get("estado")) || "PENDIENTE".equalsIgnoreCase(d.get("estado")))
                .count();

        long alertas = 1; // 1 alerta fija para el mockup

        // Construir JSON de respuesta
        StringBuilder activity = new StringBuilder();
        if (auditoria != null && !auditoria.isEmpty()) {
            activity.append("Últimas operaciones: ");
            int limit = Math.min(auditoria.size(), 3);
            for (int i = auditoria.size() - 1; i >= auditoria.size() - limit; i--) {
                Map<String, String> log = auditoria.get(i);
                activity.append("[").append(log.get("fecha")).append("] ")
                        .append(log.get("usuario")).append(": ")
                        .append(log.get("accion")).append(" | ");
            }
        } else {
            activity.append("Sin actividad reciente.");
        }

        return "{" +
                "\"usuariosActivos\":\"" + usuariosActivos + "\"," +
                "\"expedientesAbiertos\":\"" + expedientesAbiertos + "\"," +
                "\"documentosPendientes\":\"" + documentosPendientes + "\"," +
                "\"alertas\":\"" + alertas + "\"," +
                "\"actividad\":\"" + activity.toString().replace("\"", "\\\"") + "\"" +
                "}";
    }

    @Override
    public String getHealthStatus() throws Exception {
        return "DEV Mode (Base de datos en memoria activa)";
    }
}
