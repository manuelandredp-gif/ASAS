package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ConfiguracionService;
import com.importease.admin.util.JsonUtil;

public final class ApiConfiguracionService implements ConfiguracionService {
    private final ApiClient api;
    private final AppConfig config;

    public ApiConfiguracionService(ApiClient api, AppConfig config) {
        this.api = api;
        this.config = config;
    }

    @Override
    public String getConfig() throws Exception {
        ApiResponse res = api.get(EndpointRegistry.CONFIG);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al obtener configuraciÃ³n.");
        }
        String data = JsonUtil.object(res.body(), "data");
        return data != null && !data.isBlank() ? data : res.body();
    }

    @Override
    public void saveConfig(String json) throws Exception {
        ApiResponse res = api.put(EndpointRegistry.CONFIG, json);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al guardar configuración: " + res.body());
        }
    }

    @Override
    public String testConnection() throws Exception {
        ApiResponse res = api.get(EndpointRegistry.HEALTH);
        if (!res.ok()) {
            throw new RuntimeException("Error HTTP " + res.statusCode() + " al conectar con el backend.");
        }
        return res.body();
    }

    @Override
    public void clearDevData() throws Exception {
        throw new UnsupportedOperationException("La limpieza de datos DEV no está disponible en modo de conexión API.");
    }

    @Override
    public void restoreDevData() throws Exception {
        throw new UnsupportedOperationException("La restauración de datos DEV no está disponible en modo de conexión API.");
    }

    @Override
    public String exportDevData() throws Exception {
        throw new UnsupportedOperationException("La exportación de datos DEV no está disponible en modo de conexión API.");
    }
}
