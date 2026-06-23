package com.importease.admin.service.impl.dev;

import com.importease.admin.service.RestriccionService;

public final class DevRestriccionService implements RestriccionService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("restricciones");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("restricciones", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("restricciones", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("restricciones", id);
    }
}
