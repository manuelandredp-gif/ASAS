package com.importease.admin.service.impl.api;

import com.importease.admin.api.ApiClient;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.service.ContenidoWebService;
import com.importease.admin.service.CrudService;

public final class ApiContenidoWebService implements ContenidoWebService {
    private final CrudService faqs;
    private final CrudService guias;
    private final CrudService glosario;
    private final CrudService avisos;

    public ApiContenidoWebService(ApiClient api) {
        this.faqs = new BaseApiService(api, EndpointRegistry.CONTENT_FAQS) {};
        this.guias = new BaseApiService(api, EndpointRegistry.CONTENT_GUIDES) {};
        this.glosario = new BaseApiService(api, EndpointRegistry.CONTENT_GLOSSARY) {};
        this.avisos = new BaseApiService(api, "/content/avisos") {};
    }

    @Override
    public CrudService getFaqsService() {
        return faqs;
    }

    @Override
    public CrudService getGuidesService() {
        return guias;
    }

    @Override
    public CrudService getGlossaryService() {
        return glosario;
    }

    @Override
    public CrudService getAvisosService() {
        return avisos;
    }
}
