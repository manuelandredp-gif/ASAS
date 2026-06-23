package com.importease.admin.service.impl.dev;

import com.importease.admin.service.ContenidoWebService;
import com.importease.admin.service.CrudService;

public final class DevContenidoWebService implements ContenidoWebService {
    private final CrudService faqs = new CrudService() {
        @Override
        public String getAll() throws Exception {
            return MockDatabase.getAll("faqs");
        }

        @Override
        public String create(String json) throws Exception {
            return MockDatabase.create("faqs", json);
        }

        @Override
        public String update(String id, String json) throws Exception {
            return MockDatabase.update("faqs", id, json);
        }

        @Override
        public String delete(String id) throws Exception {
            return MockDatabase.delete("faqs", id);
        }
    };

    private final CrudService guias = new CrudService() {
        @Override
        public String getAll() throws Exception {
            return MockDatabase.getAll("guias");
        }

        @Override
        public String create(String json) throws Exception {
            return MockDatabase.create("guias", json);
        }

        @Override
        public String update(String id, String json) throws Exception {
            return MockDatabase.update("guias", id, json);
        }

        @Override
        public String delete(String id) throws Exception {
            return MockDatabase.delete("guias", id);
        }
    };

    private final CrudService glosario = new CrudService() {
        @Override
        public String getAll() throws Exception {
            return MockDatabase.getAll("glosario");
        }

        @Override
        public String create(String json) throws Exception {
            return MockDatabase.create("glosario", json);
        }

        @Override
        public String update(String id, String json) throws Exception {
            return MockDatabase.update("glosario", id, json);
        }

        @Override
        public String delete(String id) throws Exception {
            return MockDatabase.delete("glosario", id);
        }
    };

    private final CrudService avisos = new CrudService() {
        @Override
        public String getAll() throws Exception {
            return MockDatabase.getAll("avisos");
        }

        @Override
        public String create(String json) throws Exception {
            return MockDatabase.create("avisos", json);
        }

        @Override
        public String update(String id, String json) throws Exception {
            return MockDatabase.update("avisos", id, json);
        }

        @Override
        public String delete(String id) throws Exception {
            return MockDatabase.delete("avisos", id);
        }
    };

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
