package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.DashboardService;
import com.importease.admin.util.JsonUtil;

public final class ApiDashboardService implements DashboardService {
    private final ApiClient api;

    public ApiDashboardService(ApiClient api) {
        this.api = api;
    }

    @Override
    public String getDashboardStats() throws Exception {
        ApiResponse res = api.get(EndpointRegistry.DASHBOARD);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al obtener estadÃ­sticas del dashboard.");
        }
        String data = JsonUtil.object(res.body(), "data");
        return data != null && !data.isBlank() ? data : res.body();
    }

    @Override
    public String getHealthStatus() throws Exception {
        ApiResponse res = api.get(EndpointRegistry.HEALTH);
        if (!res.ok()) {
            return "Error HTTP " + res.statusCode() + " al conectar con el backend.";
        }
        return res.body();
    }
}
