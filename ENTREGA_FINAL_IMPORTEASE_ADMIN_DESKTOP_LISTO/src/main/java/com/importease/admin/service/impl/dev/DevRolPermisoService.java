package com.importease.admin.service.impl.dev;

import com.importease.admin.service.RolPermisoService;
import com.importease.admin.util.JsonUtil;

public final class DevRolPermisoService implements RolPermisoService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("roles");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("roles", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        String res = MockDatabase.update("roles", id, json);
        String name = JsonUtil.value(json, "nombre");
        String perms = JsonUtil.value(json, "permisos");
        int count = perms == null || perms.isBlank() ? 0 : perms.split(",").length;
        MockDatabase.auditLog("Modificó permisos del rol: " + name + " (" + count + " permisos habilitados)");
        return res;
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("roles", id);
    }
}
