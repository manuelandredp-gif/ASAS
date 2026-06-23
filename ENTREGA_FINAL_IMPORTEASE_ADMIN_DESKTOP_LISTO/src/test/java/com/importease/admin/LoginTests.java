package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.AuthService;
import com.importease.admin.service.CaptchaInfo;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
        System.setProperty("importease.autorunner", "true");
    }

    @Test
    public void testCaptchaWrongFails() throws Exception {
        AuthService service = ServiceRegistry.getAuthService();
        CaptchaInfo cap = service.getCaptcha();
        
        // Pass wrong captcha code
        assertThrows(RuntimeException.class, () -> {
            service.login("admin@importease.com", "Admin123456*", cap.getCaptchaId(), "WRONG_CAPTCHA");
        });
    }

    @Test
    public void testCustomerRejected() throws Exception {
        AuthService service = ServiceRegistry.getAuthService();
        
        // Cliente común (IMPORTADOR) is rejected from desktop admin
        assertThrows(RuntimeException.class, () -> {
            service.login("cliente@importease.com", "Cliente123456*", "MOCK-ID", "BYPASS");
        });
    }

    @Test
    public void testAuditorLimited() throws Exception {
        // Auditor login passes but gets limited permissions
        AuthService service = ServiceRegistry.getAuthService();
        String sessionJson = service.login("auditor@importease.com", "Auditor123456*", "MOCK-ID", "BYPASS");
        
        assertNotNull(sessionJson);
        assertEquals("AUDITOR", JsonUtil.value(sessionJson, "roles"));
        
        String perms = JsonUtil.value(sessionJson, "permisos");
        assertNotNull(perms);
        assertTrue(perms.contains("AUDIT:VIEW"));
        // Should NOT have user create/delete permissions
        assertFalse(perms.contains("USERS:CREATE"));
    }

    @Test
    public void testAdminEnters() throws Exception {
        // Admin logins successfully and gets all permissions
        AuthService service = ServiceRegistry.getAuthService();
        String sessionJson = service.login("admin@importease.com", "Admin123456*", "MOCK-ID", "BYPASS");
        
        assertNotNull(sessionJson);
        assertEquals("SUPER_ADMIN", JsonUtil.value(sessionJson, "roles"));
        
        String perms = JsonUtil.value(sessionJson, "permisos");
        assertNotNull(perms);
        assertTrue(perms.contains("USERS:CREATE"));
        assertTrue(perms.contains("ROLES:UPDATE"));
    }
}
