package com.importease.admin.service.impl.dev;

import com.importease.admin.service.FuenteService;

public final class DevFuenteService implements FuenteService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("fuentes");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("fuentes", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("fuentes", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("fuentes", id);
    }
}
