package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.service.CrudService;
import com.importease.admin.util.JsonUtil;

public abstract class BaseApiService implements CrudService {
    protected final ApiClient api;
    protected final String endpoint;

    protected BaseApiService(ApiClient api, String endpoint) {
        this.api = api;
        this.endpoint = endpoint;
    }

    @Override
    public String getAll() throws Exception {
        ApiResponse res = api.get(endpoint);
        if (!res.ok()) throw new RuntimeException("Error HTTP " + res.statusCode() + " al obtener datos.");
        String data = JsonUtil.object(res.body(), "data");
        return data != null && !data.isBlank() ? data : res.body();
    }

    @Override
    public String create(String json) throws Exception {
        ApiResponse res = api.post(endpoint, json);
        if (!res.ok()) throw new RuntimeException("Error HTTP " + res.statusCode() + " al crear registro: " + res.body());
        return res.body();
    }

    @Override
    public String update(String id, String json) throws Exception {
        ApiResponse res = api.put(endpoint + "/" + id, json);
        if (!res.ok()) throw new RuntimeException("Error HTTP " + res.statusCode() + " al actualizar registro: " + res.body());
        return res.body();
    }

    @Override
    public String delete(String id) throws Exception {
        ApiResponse res = api.delete(endpoint + "/" + id);
        if (!res.ok()) throw new RuntimeException("Error HTTP " + res.statusCode() + " al eliminar registro.");
        return res.body();
    }
}
