package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ContenidoWebService;
import com.importease.admin.service.CrudService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.util.JsonUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class ContentWebTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testGuidesCrud() throws Exception {
        ContenidoWebService webService = ServiceRegistry.getContenidoWebService();
        CrudService guidesService = webService.getGuidesService();

        int before = JsonUtil.objects(guidesService.getAll()).size();

        // Create
        String payload = "{\"titulo\":\"Guía de Prueba\",\"contenido\":\"Contenido de prueba de la guía.\",\"nivel\":\"Principiante\"}";
        String res = guidesService.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(guidesService.getAll()).size());

        // Publish (update status to Publicado)
        String updatePayload = "{\"estado\":\"Publicado\"}";
        String updated = guidesService.update(id, updatePayload);
        assertEquals("Publicado", JsonUtil.value(updated, "estado"));

        // Clean
        guidesService.delete(id);
        assertEquals(before, JsonUtil.objects(guidesService.getAll()).size());
    }

    @Test
    public void testFaqsCrud() throws Exception {
        ContenidoWebService webService = ServiceRegistry.getContenidoWebService();
        CrudService faqsService = webService.getFaqsService();

        int before = JsonUtil.objects(faqsService.getAll()).size();

        // Create
        String payload = "{\"pregunta\":\"¿Pregunta de prueba?\",\"respuesta\":\"Respuesta de prueba.\",\"categoria\":\"Trámites\"}";
        String res = faqsService.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(faqsService.getAll()).size());

        // Clean
        faqsService.delete(id);
    }

    @Test
    public void testGlossaryCrud() throws Exception {
        ContenidoWebService webService = ServiceRegistry.getContenidoWebService();
        CrudService glossaryService = webService.getGlossaryService();

        int before = JsonUtil.objects(glossaryService.getAll()).size();

        // Create
        String payload = "{\"termino\":\"TERM_TEST\",\"definicion\":\"Definición de prueba.\",\"categoria\":\"Incoterms\"}";
        String res = glossaryService.create(payload);
        String id = JsonUtil.value(res, "id");
        assertNotNull(id);

        assertEquals(before + 1, JsonUtil.objects(glossaryService.getAll()).size());

        // Clean
        glossaryService.delete(id);
    }
}
