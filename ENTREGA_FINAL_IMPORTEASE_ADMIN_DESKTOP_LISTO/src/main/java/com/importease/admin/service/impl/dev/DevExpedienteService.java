package com.importease.admin.service.impl.dev;

import com.importease.admin.service.ExpedienteService;

public final class DevExpedienteService implements ExpedienteService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("expedientes");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("expedientes", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        return MockDatabase.update("expedientes", id, json);
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("expedientes", id);
    }

    @Override
    public void updateEstado(String id, String estado) throws Exception {
        MockDatabase.update("expedientes", id, "{\"estado\":\"" + estado + "\"}");
        MockDatabase.auditLog("Estado del expediente " + id + " cambiado a: " + estado);
    }
}
