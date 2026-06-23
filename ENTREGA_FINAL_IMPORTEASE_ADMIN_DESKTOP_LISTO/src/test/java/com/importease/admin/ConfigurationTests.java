package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ConfiguracionService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.service.impl.dev.MockDatabase;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConfigurationTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testSaveConfig() throws Exception {
        ConfiguracionService service = ServiceRegistry.getConfiguracionService();
        String original = service.getConfig();
        
        String newConfig = "{\n  \"api.baseUrl\": \"http://localhost:9999/api\"\n}";
        service.saveConfig(newConfig);
        
        assertEquals(newConfig, service.getConfig());
        
        // Restore
        service.saveConfig(original);
    }

    @Test
    public void testTestConnection() throws Exception {
        ConfiguracionService service = ServiceRegistry.getConfiguracionService();
        String result = service.testConnection();
        assertNotNull(result);
        assertTrue(result.contains("exitosa") || result.contains("DEV"));
    }

    @Test
    public void testClearAndRestoreDevData() throws Exception {
        // Clear all collections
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
        
        // Assert they are empty
        assertTrue(MockDatabase.getRawList("usuarios").isEmpty());
        
        // Reseed
        MockDatabase.initialize();
        
        // Assert they are restored
        assertFalse(MockDatabase.getRawList("usuarios").isEmpty());
        assertFalse(MockDatabase.getRawList("catalogos").isEmpty());
        assertFalse(MockDatabase.getRawList("faqs").isEmpty());
        assertFalse(MockDatabase.getRawList("guias").isEmpty());
        assertFalse(MockDatabase.getRawList("glosario").isEmpty());
        assertFalse(MockDatabase.getRawList("avisos").isEmpty());
    }
}
