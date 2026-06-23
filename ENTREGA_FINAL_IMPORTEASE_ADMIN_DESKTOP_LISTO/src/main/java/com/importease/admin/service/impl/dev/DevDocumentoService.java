package com.importease.admin.service.impl.dev;

import com.importease.admin.service.DocumentoService;
import java.util.List;
import java.util.Map;

public final class DevDocumentoService implements DocumentoService {
    @Override
    public String getAll() throws Exception {
        return MockDatabase.getAll("documentos");
    }

    @Override
    public String create(String json) throws Exception {
        return MockDatabase.create("documentos", json);
    }

    @Override
    public String update(String id, String json) throws Exception {
        String res = MockDatabase.update("documentos", id, json);
        Map<String, String> fields = com.importease.admin.util.JsonUtil.fields(json);
        if (fields.containsKey("estado")) {
            String state = fields.get("estado");
            String obs = fields.getOrDefault("observacion", "");
            updateExpedienteStateIfCorresponds(id, state, obs);
        }
        return res;
    }

    @Override
    public String delete(String id) throws Exception {
        return MockDatabase.delete("documentos", id);
    }

    @Override
    public void aprobar(String id) throws Exception {
        MockDatabase.update("documentos", id, "{\"estado\":\"APROBADO\",\"observacion\":\"\"}");
        MockDatabase.auditLog("Aprobación del documento ID: " + id);
        updateExpedienteStateIfCorresponds(id, "APROBADO", "");
    }

    @Override
    public void observar(String id, String observacion) throws Exception {
        String escaped = observacion.replace("\"", "\\\"");
        MockDatabase.update("documentos", id, "{\"estado\":\"OBSERVADO\",\"observacion\":\"" + escaped + "\"}");
        MockDatabase.auditLog("Observación colocada en documento ID " + id + ": " + observacion);
        updateExpedienteStateIfCorresponds(id, "OBSERVADO", observacion);
    }

    @Override
    public void rechazar(String id) throws Exception {
        MockDatabase.update("documentos", id, "{\"estado\":\"RECHAZADO\",\"observacion\":\"Rechazado por el revisor\"}");
        MockDatabase.auditLog("Rechazo del documento ID: " + id);
        updateExpedienteStateIfCorresponds(id, "RECHAZADO", "Rechazado por el revisor");
    }

    private void updateExpedienteStateIfCorresponds(String docId, String newDocState, String reason) {
        try {
            List<Map<String, String>> docs = MockDatabase.getRawList("documentos");
            if (docs == null) return;
            Map<String, String> doc = docs.stream().filter(d -> docId.equals(d.get("id"))).findFirst().orElse(null);
            if (doc == null) return;
            String expId = doc.get("expedienteId");
            if (expId == null || expId.isBlank()) return;

            List<Map<String, String>> exps = MockDatabase.getRawList("expedientes");
            if (exps == null) return;
            Map<String, String> exp = exps.stream().filter(e -> expId.equals(e.get("id"))).findFirst().orElse(null);
            if (exp == null) return;

            if ("OBSERVADO".equals(newDocState)) {
                exp.put("estado", "OBSERVADO");
                exp.put("observacion", "Documento observado: " + reason);
                MockDatabase.auditLog("Expediente " + expId + " marcado como OBSERVADO automáticamente.");
            } else if ("RECHAZADO".equals(newDocState)) {
                exp.put("estado", "RECHAZADO");
                exp.put("observacion", "Documento rechazado: " + reason);
                MockDatabase.auditLog("Expediente " + expId + " marcado como RECHAZADO automáticamente.");
            } else if ("APROBADO".equals(newDocState)) {
                boolean allApproved = true;
                for (Map<String, String> d : docs) {
                    if (expId.equals(d.get("expedienteId"))) {
                        if (!"APROBADO".equals(d.get("estado"))) {
                            allApproved = false;
                            break;
                        }
                    }
                }
                if (allApproved) {
                    exp.put("estado", "APROBADO");
                    exp.put("observacion", "");
                    MockDatabase.auditLog("Expediente " + expId + " marcado como APROBADO automáticamente.");
                } else {
                    exp.put("estado", "EN_PROCESO");
                    MockDatabase.auditLog("Expediente " + expId + " en curso.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
