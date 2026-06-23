package com.importease.admin.service;

public interface ConfiguracionService {
    String getConfig() throws Exception;
    void saveConfig(String json) throws Exception;
    String testConnection() throws Exception;
    void clearDevData() throws Exception;
    void restoreDevData() throws Exception;
    String exportDevData() throws Exception;
}
