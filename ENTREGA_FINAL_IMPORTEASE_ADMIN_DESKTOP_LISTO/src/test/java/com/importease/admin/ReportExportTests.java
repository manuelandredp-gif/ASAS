package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.service.impl.dev.MockDatabase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ReportExportTests {

    @BeforeAll
    public static void setUp() {
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
    }

    @Test
    public void testGenerateAndExportCSVReport() throws Exception {
        File dir = new File("./reports");
        if (!dir.exists()) dir.mkdirs();
        
        generateReport("usuarios", "reporte_usuarios_final.csv");
        generateReport("expedientes", "reporte_expedientes_final.csv");
        generateReport("auditoria", "reporte_auditoria_final.csv");
    }

    private void generateReport(String tableName, String fileName) throws Exception {
        List<Map<String, String>> data = MockDatabase.getRawList(tableName);
        if (data == null || data.isEmpty()) return;

        StringBuilder csv = new StringBuilder();
        Map<String, String> first = data.get(0);
        for (String key : first.keySet()) {
            csv.append(key).append(";");
        }
        csv.append("\n");
        for (Map<String, String> r : data) {
            for (String val : r.values()) {
                csv.append(val == null ? "" : val.replace(';', ',').replace('\n', ' ')).append(";");
            }
            csv.append("\n");
        }

        File file = new File("./reports", fileName);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
        }
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }
}
