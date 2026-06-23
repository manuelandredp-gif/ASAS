package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.RolPermisoService;

public final class ApiRolPermisoService extends BaseApiService implements RolPermisoService {
    public ApiRolPermisoService(ApiClient api) {
        super(api, EndpointRegistry.ROLES);
    }
}
