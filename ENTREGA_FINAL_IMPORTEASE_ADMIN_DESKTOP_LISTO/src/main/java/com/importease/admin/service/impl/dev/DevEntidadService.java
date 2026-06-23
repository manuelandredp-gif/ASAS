package com.importease.admin.service.impl.dev;

import com.importease.admin.service.EntidadService;

public final class DevEntidadService implements EntidadService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("entidades");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("entidades", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("entidades", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("entidades", id);
    }
}
