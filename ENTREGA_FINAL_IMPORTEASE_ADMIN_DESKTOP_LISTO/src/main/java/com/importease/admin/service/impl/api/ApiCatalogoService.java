package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.CatalogoService;

public final class ApiCatalogoService extends BaseApiService implements CatalogoService {
    public ApiCatalogoService(ApiClient api) {
        super(api, EndpointRegistry.CATALOGS);
    }
}
