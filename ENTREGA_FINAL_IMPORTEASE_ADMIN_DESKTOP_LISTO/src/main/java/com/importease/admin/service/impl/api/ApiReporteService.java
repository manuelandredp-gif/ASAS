package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.ReporteService;
import com.importease.admin.util.JsonUtil;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public final class ApiReporteService implements ReporteService {
    private final ApiClient api;

    public ApiReporteService(ApiClient api) {
        this.api = api;
    }

    @Override
    public byte[] exportReport(String type, String actorEmail) throws Exception {
        String path = EndpointRegistry.REPORTS_EXPORT + api.query(Map.of("tipo", type, "actorEmail", actorEmail));
        ApiResponse res = api.get(path);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al exportar reporte: " + res.body());
        }
        return res.body().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public List<Map<String, String>> getReportData(String type) throws Exception {
        String path = EndpointRegistry.REPORTS_DATA + api.query(Map.of("tipo", type));
        ApiResponse res = api.get(path);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al obtener datos del reporte: " + res.body());
        }
        String data = JsonUtil.object(res.body(), "data");
        return JsonUtil.objects(data != null && !data.isBlank() ? data : res.body());
    }

    @Override
    public String generateAndSaveReport(String collection, String filterState, String format, String actorEmail) throws Exception {
        String path = EndpointRegistry.REPORTS_GENERATE;
        String body = ApiClient.json(Map.of(
            "tipo", collection,
            "coleccion", collection,
            "estadoFiltro", filterState == null ? "" : filterState,
            "formato", format,
            "actorEmail", actorEmail
        ));
        ApiResponse res = api.post(path, body);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al generar reporte: " + res.body());
        }
        String data = JsonUtil.object(res.body(), "data");
        return data != null && !data.isBlank() ? data : res.body();
    }
}
