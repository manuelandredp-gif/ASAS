package com.importease.admin.service.impl.dev;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ConfiguracionService;

public final class DevConfiguracionService implements ConfiguracionService {
    private final AppConfig config;
    private String localJsonConfig = "{\n  \"app.name\": \"ImportEase Admin Desktop\",\n  \"app.version\": \"1.0.0\",\n  \"app.mode\": \"DEV\",\n  \"api.baseUrl\": \"http://localhost:8082/Importease\",\n  \"security.sessionTimeout\": 1800,\n  \"security.captchaLength\": 5,\n  \"feature.allowLocalDbExport\": true,\n  \"theme.current\": \"premium-slate-glass\"\n}";

    public DevConfiguracionService(AppConfig config) {
        this.config = config;
    }

    @Override
    public String getConfig() throws Exception {
        return localJsonConfig;
    }

    @Override
    public void saveConfig(String json) throws Exception {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("La configuración no puede estar vacía.");
        }
        this.localJsonConfig = json;
        MockDatabase.auditLog("Configuración del sistema actualizada localmente.");
    }

    @Override
    public String testConnection() throws Exception {
        return "Conexión local exitosa. Modo desarrollo (DEV) activo.";
    }

    @Override
    public void clearDevData() throws Exception {
        MockDatabase.getRawList("usuarios").clear();
        MockDatabase.getRawList("roles").clear();
        MockDatabase.getRawList("expedientes").clear();
        MockDatabase.getRawList("documentos").clear();
        MockDatabase.getRawList("restricciones").clear();
        MockDatabase.getRawList("entidades").clear();
        MockDatabase.getRawList("fuentes").clear();
        MockDatabase.getRawList("catalogos").clear();
        MockDatabase.getRawList("faqs").clear();
        MockDatabase.getRawList("guias").clear();
        MockDatabase.getRawList("glosario").clear();
        MockDatabase.getRawList("avisos").clear();
        MockDatabase.getRawList("auditoria").clear();
        MockDatabase.auditLog("Limpieza total de datos DEV realizada.");
    }

    @Override
    public void restoreDevData() throws Exception {
        MockDatabase.getRawList("usuarios").clear();
        MockDatabase.getRawList("roles").clear();
        MockDatabase.getRawList("expedientes").clear();
        MockDatabase.getRawList("documentos").clear();
        MockDatabase.getRawList("restricciones").clear();
        MockDatabase.getRawList("entidades").clear();
        MockDatabase.getRawList("fuentes").clear();
        MockDatabase.getRawList("catalogos").clear();
        MockDatabase.getRawList("faqs").clear();
        MockDatabase.getRawList("guias").clear();
        MockDatabase.getRawList("glosario").clear();
        MockDatabase.getRawList("avisos").clear();
        MockDatabase.getRawList("auditoria").clear();
        MockDatabase.initialize();
        MockDatabase.auditLog("Restauración total de datos DEV realizada.");
    }

    @Override
    public String exportDevData() throws Exception {
        java.io.File reportsDir = new java.io.File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }
        java.io.File file = new java.io.File(reportsDir, "mock_database_export.json");
        
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        String[] collections = {"usuarios", "roles", "expedientes", "documentos", "restricciones", "entidades", "fuentes", "catalogos", "faqs", "guias", "glosario", "avisos", "auditoria"};
        for (int i = 0; i < collections.length; i++) {
            if (i > 0) sb.append(",\n");
            sb.append("  \"").append(collections[i]).append("\": ").append(MockDatabase.getAll(collections[i]));
        }
        sb.append("\n}");
        
        try (java.io.FileWriter fw = new java.io.FileWriter(file)) {
            fw.write(sb.toString());
        }
        MockDatabase.auditLog("Exportación de datos DEV realizada.");
        return file.getName();
    }
}
