package com.importease.admin;

import com.importease.admin.api.ApiClient;
import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.service.AuthService;
import com.importease.admin.service.CaptchaInfo;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.service.UsuarioService;
import com.importease.admin.service.impl.dev.MockDatabase;
import com.importease.admin.util.JsonUtil;

import java.util.*;

public final class ServiceTests {
    private static int totalTests = 0;
    private static int passedTests = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("🧪 Iniciando Análisis y Pruebas del Proyecto ImportEase...");
        System.out.println("=========================================================");

        try {
            runJsonUtilTests();
            runApiClientTests();
            runServiceRegistryTests();
            runAuthServiceTests();
            runCrudServiceTests();

            System.out.println("\n=========================================================");
            System.out.printf("📊 RESUMEN DE PRUEBAS: %d/%d exitosas.\n", passedTests, totalTests);
            if (failures.isEmpty()) {
                System.out.println("🟢 TODAS LAS PRUEBAS PASARON CORRECTAMENTE!");
                System.exit(0);
            } else {
                System.err.println("🔴 SE ENCONTRARON FALLAS EN LAS PRUEBAS:");
                for (String failure : failures) {
                    System.err.println("   - " + failure);
                }
                System.exit(1);
            }
        } catch (Throwable t) {
            System.err.println("💥 Ocurrió una excepción fatal durante la ejecución de las pruebas:");
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void assertEqual(String name, Object expected, Object actual) {
        totalTests++;
        if (Objects.equals(expected, actual)) {
            passedTests++;
            System.out.printf("  ✔ %s: OK\n", name);
        } else {
            String err = String.format("%s: Se esperaba '%s' pero se obtuvo '%s'", name, expected, actual);
            failures.add(err);
            System.err.printf("  ❌ %s: FALLÓ (esperado '%s', obtenido '%s')\n", name, expected, actual);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        totalTests++;
        if (condition) {
            passedTests++;
            System.out.printf("  ✔ %s: OK\n", name);
        } else {
            failures.add(name + ": Se esperaba verdadero pero fue falso");
            System.err.printf("  ❌ %s: FALLÓ\n", name);
        }
    }

    private static void runJsonUtilTests() {
        System.out.println("\n--- [Pruebas: JsonUtil] ---");
        
        // 1. Test clean utility
        assertEqual("Clean null text", "", JsonUtil.clean(null));
        assertEqual("Clean plain word", "hola", JsonUtil.clean("hola"));
        assertEqual("Clean quoted word", "hola", JsonUtil.clean("\"hola\""));
        assertEqual("Clean JSON null token", "", JsonUtil.clean("null"));
        assertEqual("Clean JSON NULL token (case)", "", JsonUtil.clean("NULL"));
        
        // VERIFICAR FIX CRÍTICO:
        assertEqual("Clean word containing 'null' (anulación)", "anulación", JsonUtil.clean("anulación"));
        assertEqual("Clean word containing 'null' (anulado)", "anulado", JsonUtil.clean("anulado"));
        assertEqual("Clean word containing 'null' (nullify)", "nullify", JsonUtil.clean("nullify"));

        // 2. Test value extraction
        String json = "{\"id\":\"EXP-001\",\"estado\":\"ACTIVO\",\"usuario\":null}";
        assertEqual("Extract present key 'id'", "EXP-001", JsonUtil.value(json, "id"));
        assertEqual("Extract present key 'estado'", "ACTIVO", JsonUtil.value(json, "estado"));
        assertEqual("Extract null value", "", JsonUtil.value(json, "usuario"));
        assertEqual("Extract missing key", null, JsonUtil.value(json, "no_existe"));

        // 3. Test collect objects
        String listJson = "[{\"id\":\"1\",\"name\":\"A\"},{\"id\":\"2\",\"name\":\"B\"}]";
        List<Map<String, String>> objs = JsonUtil.objects(listJson);
        assertEqual("Parse list size", 2, objs.size());
        assertEqual("First object id", "1", objs.get(0).get("id"));
        assertEqual("First object name", "A", objs.get(0).get("name"));
        assertEqual("Second object id", "2", objs.get(1).get("id"));
    }

    private static void runApiClientTests() {
        System.out.println("\n--- [Pruebas: ApiClient] ---");

        // 1. Query building
        Map<String, String> params = new LinkedHashMap<>();
        params.put("q", "busqueda");
        params.put("filtro", "a b");
        params.put("vacio", null);
        String query = new ApiClient("http://localhost:8080").query(params);
        assertEqual("Query string building", "?q=busqueda&filtro=a+b&vacio=", query);

        // 2. JSON serialization escaping
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("nombre", "Juan \"Revisor\"");
        map.put("codigo", 123);
        map.put("activo", true);
        String expectedJson = "{\"nombre\":\"Juan \\\"Revisor\\\"\",\"codigo\":123,\"activo\":true}";
        assertEqual("JSON serialization", expectedJson, ApiClient.json(map));
    }

    private static void runServiceRegistryTests() {
        System.out.println("\n--- [Pruebas: ServiceRegistry] ---");

        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);

        assertEqual("ServiceRegistry mode", "DEV", ServiceRegistry.getMode());
        assertTrue("AuthService registered", ServiceRegistry.getAuthService() != null);
        assertTrue("UsuarioService registered", ServiceRegistry.getUsuarioService() != null);
        assertTrue("ExpedienteService registered", ServiceRegistry.getExpedienteService() != null);
        assertTrue("DocumentoService registered", ServiceRegistry.getDocumentoService() != null);
    }

    private static void runAuthServiceTests() throws Exception {
        System.out.println("\n--- [Pruebas: AuthService] ---");

        System.setProperty("importease.autorunner", "true");
        AuthService auth = ServiceRegistry.getAuthService();
        CaptchaInfo captcha = auth.getCaptcha();
        assertTrue("Captcha ID generated", captcha.getCaptchaId() != null && !captcha.getCaptchaId().isBlank());
        assertTrue("Captcha image base64 generated", captcha.getImageBase64() != null && captcha.getImageBase64().startsWith("data:image/png;base64,"));

        // Test login success with BYPASS captcha
        String sessionJson = auth.login("admin@importease.com", "Admin123456*", captcha.getCaptchaId(), "BYPASS");
        assertEqual("Admin session email", "admin@importease.com", JsonUtil.value(sessionJson, "email"));
        assertEqual("Admin session name", "Administrador General", JsonUtil.value(sessionJson, "nombre"));
        assertEqual("Admin session role", "SUPER_ADMIN", JsonUtil.value(sessionJson, "roles"));

        // Test login wrong credentials
        boolean failed = false;
        try {
            auth.login("admin@importease.com", "incorrecta", captcha.getCaptchaId(), "BYPASS");
        } catch (Exception ex) {
            failed = true;
        }
        assertTrue("Login failed with incorrect password", failed);
    }

    private static void runCrudServiceTests() throws Exception {
        System.out.println("\n--- [Pruebas: CRUD Services (MockDatabase)] ---");

        UsuarioService userService = ServiceRegistry.getUsuarioService();
        
        // 1. Read list
        String listJson = userService.getAll();
        List<Map<String, String>> users = JsonUtil.objects(listJson);
        assertTrue("User list not empty", !users.isEmpty());
        
        int initialCount = users.size();

        String createPayload = "{\"email\":\"nuevo@importease.com\",\"nombre\":\"Nuevo Test User\",\"roles\":\"OPERADOR_ADUANERO\",\"estado\":\"ACTIVO\",\"password\":\"NewPass123!\"}";
        String createdJson = userService.create(createPayload);
        String createdId = JsonUtil.value(createdJson, "id");
        assertTrue("User created and ID assigned", createdId != null && !createdId.isBlank());

        // Verify count increased
        List<Map<String, String>> usersAfterCreate = JsonUtil.objects(userService.getAll());
        assertEqual("User count increased by 1", initialCount + 1, usersAfterCreate.size());

        // 3. Update user
        String updatePayload = "{\"nombre\":\"Nombre Modificado\",\"estado\":\"SUSPENDIDO\"}";
        String updatedJson = userService.update(createdId, updatePayload);
        assertEqual("User name updated", "Nombre Modificado", JsonUtil.value(updatedJson, "nombre"));
        assertEqual("User state updated", "SUSPENDIDO", JsonUtil.value(updatedJson, "estado"));

        // 4. Delete user
        String deletedStr = userService.delete(createdId);
        assertEqual("User deleted successfully", "true", deletedStr);

        // Verify count back to initial
        List<Map<String, String>> usersAfterDelete = JsonUtil.objects(userService.getAll());
        assertEqual("User count returned to initial", initialCount, usersAfterDelete.size());
    }
}
