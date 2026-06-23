package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.ExpedienteService;
import java.util.Map;

public final class ApiExpedienteService extends BaseApiService implements ExpedienteService {
    public ApiExpedienteService(ApiClient api) {
        super(api, EndpointRegistry.EXPEDIENTS);
    }

    @Override
    public void updateEstado(String id, String estado) throws Exception {
        String json = ApiClient.json(Map.of("estado", estado));
        ApiResponse res = api.patch(endpoint + "/" + id + "/estado", json);
        if (!res.ok()) {
            throw new RuntimeException("Error al cambiar estado del expediente: HTTP " + res.statusCode() + " - " + res.body());
        }
    }
}
