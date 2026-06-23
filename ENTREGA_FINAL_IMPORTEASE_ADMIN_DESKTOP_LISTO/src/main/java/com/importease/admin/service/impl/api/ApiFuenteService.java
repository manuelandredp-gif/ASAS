package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.FuenteService;

public final class ApiFuenteService extends BaseApiService implements FuenteService {
    public ApiFuenteService(ApiClient api) {
        super(api, EndpointRegistry.SOURCES);
    }
}
