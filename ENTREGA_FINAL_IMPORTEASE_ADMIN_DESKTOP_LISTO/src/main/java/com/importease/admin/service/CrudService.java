package com.importease.admin.service;

public interface CrudService {
    String getAll() throws Exception;
    String create(String json) throws Exception;
    String update(String id, String json) throws Exception;
    String delete(String id) throws Exception;
}
