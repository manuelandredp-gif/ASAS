package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.RolPermisoService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class PermissionTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testUpdatePermissions() throws Exception {
        RolPermisoService service = ServiceRegistry.getRolPermisoService();
        List<Map<String, String>> list = JsonUtil.objects(service.getAll());
        
        Map<String, String> operador = list.stream()
                .filter(r -> "OPERADOR_ADUANERO".equals(r.get("nombre")))
                .findFirst().orElse(null);
                
        assertNotNull(operador);
        String id = operador.get("id");
        
        // Add a permission
        String payload = "{\"nombre\":\"OPERADOR_ADUANERO\",\"descripcion\":\"Operación de expedientes\",\"permisos\":\"DASHBOARD:VIEW,EXPEDIENTS:VIEW,NEW_PERM\"}";
        String res = service.update(id, payload);
        
        assertTrue(JsonUtil.value(res, "permisos").contains("NEW_PERM"));
        
        // Restore
        String restorePayload = "{\"nombre\":\"OPERADOR_ADUANERO\",\"descripcion\":\"Operación de expedientes\",\"permisos\":\"DASHBOARD:VIEW,EXPEDIENTS:VIEW\"}";
        service.update(id, restorePayload);
    }

    @Test
    public void testProtectSuperAdmin() throws Exception {
        RolPermisoService service = ServiceRegistry.getRolPermisoService();
        List<Map<String, String>> list = JsonUtil.objects(service.getAll());
        
        Map<String, String> superAdmin = list.stream()
                .filter(r -> "SUPER_ADMIN".equals(r.get("nombre")))
                .findFirst().orElse(null);
                
        assertNotNull(superAdmin);
        String id = superAdmin.get("id");
        
        // Try to update permissions of SUPER_ADMIN
        String payload = "{\"nombre\":\"SUPER_ADMIN\",\"descripcion\":\"Total\",\"permisos\":\"READ_ONLY\"}";
        
        assertThrows(IllegalArgumentException.class, () -> {
            service.update(id, payload);
        });
    }
}
