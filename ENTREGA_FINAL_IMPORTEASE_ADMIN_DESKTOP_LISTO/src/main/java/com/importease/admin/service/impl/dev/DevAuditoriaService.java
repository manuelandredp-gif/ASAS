package com.importease.admin.service.impl.dev;

import com.importease.admin.service.AuditoriaService;

public final class DevAuditoriaService implements AuditoriaService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("auditoria");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("auditoria", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("auditoria", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("auditoria", id);
    }
}
