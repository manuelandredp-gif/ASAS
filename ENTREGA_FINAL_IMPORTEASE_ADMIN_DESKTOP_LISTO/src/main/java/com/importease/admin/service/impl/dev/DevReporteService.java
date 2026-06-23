package com.importease.admin.service.impl.dev;

import com.importease.admin.service.ReporteService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

public final class DevReporteService implements ReporteService {

    @Override
    public byte[] exportReport(String type, String actorEmail) throws Exception {
        String collection = type;
        if ("usuarios".equalsIgnoreCase(type)) collection = "usuarios";
        else if ("expedientes".equalsIgnoreCase(type)) collection = "expedientes";
        else if ("documentos".equalsIgnoreCase(type)) collection = "documentos";
        else if ("restricciones".equalsIgnoreCase(type)) collection = "restricciones";
        else if ("auditoria".equalsIgnoreCase(type)) collection = "auditoria";

        List<Map<String, String>> list = MockDatabase.getRawList(collection);
        if (list == null || list.isEmpty()) {
            return "ID;Mensaje\n1;No hay datos disponibles en esta coleccion para exportar.".getBytes(StandardCharsets.UTF_8);
        }

        // Obtener todas las columnas
        Set<String> columns = new LinkedHashSet<>();
        for (Map<String, String> row : list) {
            columns.addAll(row.keySet());
        }

        StringBuilder csv = new StringBuilder();
        // Escribir cabecera
        int colCount = 0;
        for (String col : columns) {
            if (colCount++ > 0) csv.append(";");
            csv.append(col);
        }
        csv.append("\n");

        // Escribir filas
        for (Map<String, String> row : list) {
            colCount = 0;
            for (String col : columns) {
                if (colCount++ > 0) csv.append(";");
                String val = row.getOrDefault(col, "");
                csv.append(val.replace(";", ","));
            }
            csv.append("\n");
        }

        MockDatabase.auditLog("Reporte exportado manualmente: " + type, actorEmail);
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public List<Map<String, String>> getReportData(String type) throws Exception {
        return MockDatabase.getRawList(type);
    }

    @Override
    public String generateAndSaveReport(String collection, String filterState, String format, String actorEmail) throws Exception {
        List<Map<String, String>> dbRows = MockDatabase.getRawList(collection);
        if (dbRows == null) {
            dbRows = java.util.Collections.emptyList();
        }

        List<Map<String, String>> filtered = new java.util.ArrayList<>();
        for (Map<String, String> r : dbRows) {
            if (filterState == null || "Todos los estados".equalsIgnoreCase(filterState)) {
                filtered.add(r);
            } else {
                String rowState = r.getOrDefault("estado", "");
                if (rowState.equalsIgnoreCase(filterState) || 
                    (rowState.equals("EN_PROCESO") && "En proceso".equalsIgnoreCase(filterState)) || 
                    (rowState.equals("APROBADO") && "Completado".equalsIgnoreCase(filterState)) ||
                    (rowState.equals("ACTIVO") && "Completado".equalsIgnoreCase(filterState)) ||
                    (rowState.equals("ACTIVO") && "Activo".equalsIgnoreCase(filterState))) {
                    filtered.add(r);
                }
            }
        }

        StringBuilder csv = new StringBuilder();
        if (!filtered.isEmpty()) {
            Map<String, String> first = filtered.get(0);
            int colCount = 0;
            for (String key : first.keySet()) {
                if (colCount++ > 0) csv.append(";");
                csv.append(key);
            }
            csv.append("\n");
            for (Map<String, String> r : filtered) {
                colCount = 0;
                for (String key : first.keySet()) {
                    if (colCount++ > 0) csv.append(";");
                    String val = r.getOrDefault(key, "");
                    csv.append(val == null ? "" : val.replace(';', ','));
                }
                csv.append("\n");
            }
        } else {
            csv.append("Sin datos;");
        }

        java.io.File dir = new java.io.File("./reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String timestamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());
        String fileName = "reporte_" + collection + "_" + timestamp + "." + format.toLowerCase();
        java.io.File file = new java.io.File(dir, fileName);
        
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
            out.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        String reportName = "Reporte de " + collection;
        MockDatabase.auditLog("Reporte generado: " + reportName + " en ./reports/" + fileName, actorEmail);

        return "{" +
                "\"fileName\":\"" + fileName + "\"," +
                "\"filePath\":\"" + file.getAbsolutePath().replace("\\", "\\\\") + "\"," +
                "\"recordCount\":\"" + filtered.size() + "\"," +
                "\"reportName\":\"" + reportName + "\"" +
                "}";
    }
}
