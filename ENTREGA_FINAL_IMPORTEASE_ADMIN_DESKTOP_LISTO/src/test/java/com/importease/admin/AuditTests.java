package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.AuditoriaService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.service.UsuarioService;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class AuditTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testAuditEventCreatedAfterAction() throws Exception {
        AuditoriaService auditService = ServiceRegistry.getAuditoriaService();
        UsuarioService userService = ServiceRegistry.getUsuarioService();

        // Get count before
        int auditBefore = JsonUtil.objects(auditService.getAll()).size();

        // Trigger action: create a user
        String payload = "{\"email\":\"audit_test@importease.com\",\"nombre\":\"Audit User\",\"roles\":\"OPERADOR_ADUANERO\",\"estado\":\"ACTIVO\"}";
        String userRes = userService.create(payload);
        String userId = JsonUtil.value(userRes, "id");
        assertNotNull(userId);

        // Get count after
        List<Map<String, String>> auditAfterList = JsonUtil.objects(auditService.getAll());
        int auditAfter = auditAfterList.size();

        assertTrue(auditAfter > auditBefore);

        // Verify latest log contains the action
        Map<String, String> latestLog = auditAfterList.get(auditAfter - 1);
        assertTrue(latestLog.get("accion").contains("usuarios") || latestLog.get("accion").contains("Creación"));

        // Cleanup
        userService.delete(userId);
    }
}
