package com.importease.admin.service;

public interface ExpedienteService extends CrudService {
    void updateEstado(String id, String estado) throws Exception;
}
