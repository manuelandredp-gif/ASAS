package com.importease.admin;

import com.importease.admin.api.ApiClient;
import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ServiceRegistryTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testJsonUtilClean() {
        assertEquals("", JsonUtil.clean(null));
        assertEquals("hola", JsonUtil.clean("hola"));
        assertEquals("hola", JsonUtil.clean("\"hola\""));
        assertEquals("", JsonUtil.clean("null"));
        assertEquals("anulación", JsonUtil.clean("anulación"));
    }

    @Test
    public void testJsonUtilValue() {
        String json = "{\"id\":\"EXP-001\",\"estado\":\"ACTIVO\"}";
        assertEquals("EXP-001", JsonUtil.value(json, "id"));
        assertEquals("ACTIVO", JsonUtil.value(json, "estado"));
        assertNull(JsonUtil.value(json, "usuario"));
    }

    @Test
    public void testJsonUtilObjects() {
        String listJson = "[{\"id\":\"1\",\"name\":\"A\"},{\"id\":\"2\",\"name\":\"B\"}]";
        List<Map<String, String>> objs = JsonUtil.objects(listJson);
        assertEquals(2, objs.size());
        assertEquals("1", objs.get(0).get("id"));
        assertEquals("A", objs.get(0).get("name"));
    }

    @Test
    public void testApiClientQueryAndJson() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("q", "busqueda");
        params.put("filtro", "a b");
        String query = new ApiClient("http://localhost:8080").query(params);
        assertEquals("?q=busqueda&filtro=a+b", query);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("nombre", "Juan \"Revisor\"");
        map.put("codigo", 123);
        String expectedJson = "{\"nombre\":\"Juan \\\"Revisor\\\"\",\"codigo\":123}";
        assertEquals(expectedJson, ApiClient.json(map));
    }

    @Test
    public void testServiceRegistry() {
        assertEquals("DEV", ServiceRegistry.getMode());
        assertNotNull(ServiceRegistry.getAuthService());
        assertNotNull(ServiceRegistry.getUsuarioService());
        assertNotNull(ServiceRegistry.getExpedienteService());
        assertNotNull(ServiceRegistry.getDocumentoService());
    }
}
