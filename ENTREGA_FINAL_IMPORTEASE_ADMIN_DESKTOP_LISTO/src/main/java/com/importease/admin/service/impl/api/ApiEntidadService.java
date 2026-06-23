package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.EntidadService;

public final class ApiEntidadService extends BaseApiService implements EntidadService {
    public ApiEntidadService(ApiClient api) {
        super(api, EndpointRegistry.ENTITIES);
    }
}
