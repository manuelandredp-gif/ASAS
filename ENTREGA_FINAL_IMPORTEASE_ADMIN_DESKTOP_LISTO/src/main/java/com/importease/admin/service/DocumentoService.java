package com.importease.admin.service;

public interface DocumentoService extends CrudService {
    void aprobar(String id) throws Exception;
    void observar(String id, String observacion) throws Exception;
    void rechazar(String id) throws Exception;
}
