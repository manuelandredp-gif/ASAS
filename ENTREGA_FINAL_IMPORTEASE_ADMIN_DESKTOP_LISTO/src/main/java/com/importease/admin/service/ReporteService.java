package com.importease.admin.service;

import java.util.List;
import java.util.Map;

public interface ReporteService {
    byte[] exportReport(String type, String actorEmail) throws Exception;
    List<Map<String, String>> getReportData(String type) throws Exception;
    String generateAndSaveReport(String collection, String filterState, String format, String actorEmail) throws Exception;
}
