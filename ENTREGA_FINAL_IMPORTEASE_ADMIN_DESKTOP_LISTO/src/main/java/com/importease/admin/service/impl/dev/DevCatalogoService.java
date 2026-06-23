package com.importease.admin.service.impl.dev;

import com.importease.admin.service.CatalogoService;

public final class DevCatalogoService implements CatalogoService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("catalogos");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("catalogos", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("catalogos", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("catalogos", id);
    }
}
