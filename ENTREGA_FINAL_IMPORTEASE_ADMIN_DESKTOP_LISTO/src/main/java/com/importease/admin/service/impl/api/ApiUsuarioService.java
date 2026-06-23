package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.UsuarioService;

public final class ApiUsuarioService extends BaseApiService implements UsuarioService {
    public ApiUsuarioService(ApiClient api) {
        super(api, EndpointRegistry.USERS);
    }
}
