package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.RestriccionService;

public final class ApiRestriccionService extends BaseApiService implements RestriccionService {
    public ApiRestriccionService(ApiClient api) {
        super(api, EndpointRegistry.RESTRICTIONS);
    }
}
