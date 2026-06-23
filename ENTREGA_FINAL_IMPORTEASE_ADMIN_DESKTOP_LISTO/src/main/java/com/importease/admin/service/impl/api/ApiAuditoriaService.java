package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.AuditoriaService;

public final class ApiAuditoriaService extends BaseApiService implements AuditoriaService {
    public ApiAuditoriaService(ApiClient api) {
        super(api, EndpointRegistry.AUDIT);
    }
}
