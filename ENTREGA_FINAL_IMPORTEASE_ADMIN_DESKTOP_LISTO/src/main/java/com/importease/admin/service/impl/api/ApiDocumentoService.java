package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.DocumentoService;
import java.util.Map;

public final class ApiDocumentoService extends BaseApiService implements DocumentoService {
    public ApiDocumentoService(ApiClient api) {
        super(api, EndpointRegistry.DOCUMENTS);
    }

    @Override
    public void aprobar(String id) throws Exception {
        ApiResponse res = api.patch(endpoint + "/" + id + "/aprobar", "{}");
        if (!res.ok()) {
            throw new RuntimeException("Error al aprobar documento: HTTP " + res.statusCode() + " - " + res.body());
        }
    }

    @Override
    public void observar(String id, String observacion) throws Exception {
        String json = ApiClient.json(Map.of("observacion", observacion));
        ApiResponse res = api.patch(endpoint + "/" + id + "/observar", json);
        if (!res.ok()) {
            throw new RuntimeException("Error al observar documento: HTTP " + res.statusCode() + " - " + res.body());
        }
    }

    @Override
    public void rechazar(String id) throws Exception {
        ApiResponse res = api.patch(endpoint + "/" + id + "/rechazar", "{}");
        if (!res.ok()) {
            throw new RuntimeException("Error al rechazar documento: HTTP " + res.statusCode() + " - " + res.body());
        }
    }
}
