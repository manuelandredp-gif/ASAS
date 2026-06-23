package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.*;
import com.importease.admin.service.impl.dev.MockDatabase;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class CrudFunctionalTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testUsuariosCrud() throws Exception {
        UsuarioService service = ServiceRegistry.getUsuarioService();
        
        // Count before
        int before = JsonUtil.objects(service.getAll()).size();

        // Create
        String payload = "{\"email\":\"test_crud@importease.com\",\"nombre\":\"Test User\",\"roles\":\"OPERADOR_ADUANERO\",\"estado\":\"ACTIVO\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        // Verify count
        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        // Update
        String updatePayload = "{\"nombre\":\"Test User Modificado\",\"estado\":\"BLOQUEADO\"}";
        String resUpdate = service.update(id, updatePayload);
        assertEquals("Test User Modificado", JsonUtil.value(resUpdate, "nombre"));
        assertEquals("BLOQUEADO", JsonUtil.value(resUpdate, "estado"));

        // Delete/cleanup
        service.delete(id);
        assertEquals(before, JsonUtil.objects(service.getAll()).size());
    }

    @Test
    public void testExpedientesCrud() throws Exception {
        ExpedienteService service = ServiceRegistry.getExpedienteService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"titulo\":\"Caja de Repuestos\",\"usuario\":\"operador@importease.com\",\"estado\":\"EN_PROCESO\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        // Update state
        service.updateEstado(id, "APROBADO");
        String detail = service.getAll();
        List<Map<String, String>> list = JsonUtil.objects(detail);
        Map<String, String> updatedItem = list.stream().filter(m -> id.equals(m.get("id"))).findFirst().orElse(null);
        assertNotNull(updatedItem);
        assertEquals("APROBADO", updatedItem.get("estado"));

        service.delete(id);
    }

    @Test
    public void testDocumentosCrud() throws Exception {
        DocumentoService service = ServiceRegistry.getDocumentoService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"nombre\":\"Factura Test.pdf\",\"tipo\":\"Factura Comercial\",\"estado\":\"PENDIENTE\",\"expedienteId\":\"EXP-001\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        // Approve
        service.aprobar(id);
        List<Map<String, String>> list = JsonUtil.objects(service.getAll());
        Map<String, String> approvedItem = list.stream().filter(m -> id.equals(m.get("id"))).findFirst().orElse(null);
        assertNotNull(approvedItem);
        assertEquals("APROBADO", approvedItem.get("estado"));

        // Observe
        service.observar(id, "Falta firma");
        list = JsonUtil.objects(service.getAll());
        Map<String, String> observedItem = list.stream().filter(m -> id.equals(m.get("id"))).findFirst().orElse(null);
        assertNotNull(observedItem);
        assertEquals("OBSERVADO", observedItem.get("estado"));
        assertEquals("Falta firma", observedItem.get("observacion"));

        // Clean
        service.delete(id);
    }

    @Test
    public void testRestriccionesCrud() throws Exception {
        RestriccionService service = ServiceRegistry.getRestriccionService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"entidad\":\"MTC\",\"hscode\":\"1111.11.11.11\",\"descripcion\":\"Prueba\",\"estado\":\"REVISION\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        // Disable
        String updatePayload = "{\"estado\":\"INACTIVO\"}";
        service.update(id, updatePayload);
        List<Map<String, String>> list = JsonUtil.objects(service.getAll());
        Map<String, String> item = list.stream().filter(m -> id.equals(m.get("id"))).findFirst().orElse(null);
        assertNotNull(item);
        assertEquals("INACTIVO", item.get("estado"));

        service.delete(id);
    }

    @Test
    public void testEntidadesCrud() throws Exception {
        EntidadService service = ServiceRegistry.getEntidadService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"sigla\":\"PRUEBA\",\"nombre\":\"Entidad de Prueba\",\"estado\":\"ACTIVO\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        service.delete(id);
    }

    @Test
    public void testFuentesCrud() throws Exception {
        FuenteService service = ServiceRegistry.getFuenteService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"nombre\":\"Fuente Prueba\",\"entidad\":\"SUNAT\",\"url\":\"http://test.com\",\"tipoFuente\":\"Portal Web\",\"confiabilidad\":\"Alta\",\"estado\":\"ACTIVO\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        service.delete(id);
    }

    @Test
    public void testCatalogosCrud() throws Exception {
        CatalogoService service = ServiceRegistry.getCatalogoService();
        int before = JsonUtil.objects(service.getAll()).size();

        String payload = "{\"codigoHs\":\"8888.88.88.88\",\"descripcion\":\"Test Partida\",\"adValorem\":\"0%\",\"igv\":\"16%\",\"ipm\":\"2%\",\"estado\":\"ACTIVO\"}";
        String res = service.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(service.getAll()).size());

        service.delete(id);
    }
}
