package com.importease.admin.service.impl.dev;

import com.importease.admin.service.UsuarioService;

public final class DevUsuarioService implements UsuarioService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("usuarios");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("usuarios", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        String res = MockDatabase.update("usuarios", id, json);
        if (json.contains("\"password\"")) {
            String email = com.importease.admin.util.JsonUtil.value(res, "email");
            MockDatabase.auditLog("Se restableció la contraseña para el usuario: " + email + ". Contraseña temporal generada.");
        }
        return res;
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("usuarios", id);
    }
}
