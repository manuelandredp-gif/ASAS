package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.Ui;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.io.File;
import java.io.FileOutputStream;
import java.util.*;

public final class ReportesView implements AdminModuleView {
    private final AuthSession session;
    private final ScrollPane scrollPane = new ScrollPane();
    private final VBox root = new VBox(20);

    // Filters
    private ComboBox<String> cbPeriodo;
    private ComboBox<String> cbModulo;
    private ComboBox<String> cbEstado;
    private ComboBox<String> cbFormato;
    private TableView<Map<String, String>> tableReportes;
    private BarChart<String, Number> barChart;
    private LineChart<String, Number> lineChart;
    private PieChart pieChart;
    private final ObservableList<Map<String, String>> allReportesRows = FXCollections.observableArrayList();
    private final List<Label> metricValueLabels = new ArrayList<>();

    public ReportesView(AuthSession session) {
        this.session = session;
        build();
    }

    private void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));
        root.setPrefWidth(1150);

        // 1. Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox headerText = new VBox(4, 
            Ui.label("Reportes y métricas", "page-title"),
            Ui.label("Analiza el rendimiento, volumen de importaciones y tiempos de proceso.", "page-subtitle")
        );
        Button btnGen = Ui.button("＋ Generar reporte", "primary-toolbar-button");
        btnGen.setOnAction(e -> generateReport());

        Button btnCsv = Ui.button("📊 Exportar CSV", "toolbar-button");
        btnCsv.setDisable(!session.can("REPORTS:EXPORT"));
        btnCsv.setOnAction(e -> exportReport("csv"));

        HBox actionGroup = new HBox(8, btnGen, btnCsv);
        actionGroup.setAlignment(Pos.CENTER_RIGHT);
        header.getChildren().addAll(headerText, Ui.spacer(), actionGroup);

        // 2. Metrics row (5 metrics)
        HBox metricsRow = buildMetricsRow();

        // 3. Filters row
        HBox filterRow = buildFilterRow();

        // 4. Charts row (BarChart, LineChart, PieChart)
        HBox chartsRow = buildChartsRow();

        // 5. Reports Table
        VBox tableContainer = new VBox(10);
        Label tblTitle = new Label("Resumen de reportes generados");
        tblTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px; -fx-text-fill: #0f172a;");
        
        tableReportes = buildReportesTable();
        tableContainer.getChildren().addAll(tblTitle, tableReportes);

        root.getChildren().addAll(header, metricsRow, filterRow, chartsRow, tableContainer);

        scrollPane.setContent(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        refresh();
    }

    private HBox buildMetricsRow() {
        HBox row = new HBox(12);
        row.setPadding(new Insets(10, 0, 10, 0));

        metricValueLabels.clear();

        HBox card1 = buildMetricCard("👤", "Reportes totales", "--", "Datos reales del backend", "metric-blue");
        HBox card2 = buildMetricCard("🟢", "Reportes CSV", "--", "Datos reales del backend", "metric-green");
        HBox card3 = buildMetricCard("📄", "Registros totales", "--", "Datos reales del backend", "metric-orange");
        HBox card4 = buildMetricCard("⚠️", "Tipos distintos", "--", "Datos reales del backend", "metric-red");
        HBox card5 = buildMetricCard("🕒", "Usuarios emisores", "--", "Datos reales del backend", "metric-purple");

        row.getChildren().addAll(card1, card2, card3, card4, card5);
        return row;
    }

    private HBox buildMetricCard(String icon, String titleText, String val, String trend, String styleClass) {
        HBox card = new HBox(10);
        card.getStyleClass().addAll("metric-card", styleClass);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 20px;");
        StackPane iconWrap = new StackPane(iconLbl);
        iconWrap.setPrefSize(38, 38);
        iconWrap.getStyleClass().add("metric-icon-wrap");

        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10.5px;");
        Label valLbl = new Label(val);
        valLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 16px; -fx-text-fill: #0f172a;");
        metricValueLabels.add(valLbl);
        Label trendLbl = new Label(trend);
        trendLbl.setStyle("-fx-font-size: 9.5px; -fx-text-fill: " + (trend.startsWith("-") || styleClass.contains("purple") ? "#16a34a" : (styleClass.contains("red") ? "#dc2626" : "#16a34a")) + ";");

        VBox box = new VBox(2, titleLbl, valLbl, trendLbl);
        card.getChildren().addAll(iconWrap, box);
        return card;
    }

    private HBox buildFilterRow() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(0, 0, 10, 0));

        cbPeriodo = new ComboBox<>();
        cbPeriodo.getItems().addAll("Últimos 30 días", "Este mes", "Este año", "Personalizado");
        cbPeriodo.getSelectionModel().selectFirst();

        cbModulo = new ComboBox<>();
        cbModulo.getItems().addAll("Todos los módulos", "Importaciones", "Documentos", "Usuarios", "Auditoría");
        cbModulo.getSelectionModel().selectFirst();

        cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("Todos los estados", "Completado", "En revisión", "En proceso", "Rechazadas");
        cbEstado.getSelectionModel().selectFirst();

        cbFormato = new ComboBox<>();
        cbFormato.getItems().addAll("Seleccionar formato", "CSV");
        cbFormato.getSelectionModel().selectFirst();

        Button btnApply = Ui.button("Aplicar filtros", "primary-toolbar-button");
        btnApply.setOnAction(e -> applyFilters());
        
        Button btnClean = Ui.button("Limpiar filtros", "toolbar-button");
        btnClean.setOnAction(e -> {
            cbPeriodo.getSelectionModel().selectFirst();
            cbModulo.getSelectionModel().selectFirst();
            cbEstado.getSelectionModel().selectFirst();
            cbFormato.getSelectionModel().selectFirst();
            tableReportes.setItems(allReportesRows);
        });

        row.getChildren().addAll(
            new VBox(4, Ui.label("Periodo", "field-label"), cbPeriodo),
            new VBox(4, Ui.label("Módulo", "field-label"), cbModulo),
            new VBox(4, Ui.label("Estado", "field-label"), cbEstado),
            new VBox(4, Ui.label("Formato de exportación", "field-label"), cbFormato),
            new VBox(4, new Label(""), btnApply),
            new VBox(4, new Label(""), btnClean)
        );
        return row;
    }

    private HBox buildChartsRow() {
        HBox row = new HBox(12);
        row.setPadding(new Insets(10, 0, 10, 0));

        // 1. BarChart: reportes por día
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Reportes por día");
        barChart.setLegendVisible(false);
        barChart.setPrefSize(380, 240);
        barChart.getData().clear();

        // 2. LineChart: registros acumulados
        CategoryAxis lxAxis = new CategoryAxis();
        NumberAxis lyAxis = new NumberAxis();
        lineChart = new LineChart<>(lxAxis, lyAxis);
        lineChart.setTitle("Registros acumulados");
        lineChart.setLegendVisible(false);
        lineChart.setPrefSize(380, 240);
        lineChart.getData().clear();

        // 3. PieChart: tipos de reporte
        pieChart = new PieChart();
        pieChart.setTitle("Tipos de reporte");
        pieChart.setPrefSize(340, 240);
        pieChart.setData(FXCollections.observableArrayList());

        row.getChildren().addAll(barChart, lineChart, pieChart);
        return row;
    }

    private TableView<Map<String, String>> buildReportesTable() {
        TableView<Map<String, String>> tbl = new TableView<>();
        tbl.getStyleClass().add("premium-admin-table");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tbl.setPrefHeight(220);
        tbl.setMinHeight(200);

        TableColumn<Map<String, String>, String> repCol = new TableColumn<>("Reporte");
        repCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("reporte", "")));
        repCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label icon = new Label("📊");
                    Label txt = new Label(item);
                    txt.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
                    HBox cell = new HBox(6, icon, txt);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(cell);
                }
            }
        });
        repCol.setPrefWidth(220);

        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Generado por");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("usuario", "")));
        userCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Circle av = new Circle(10, Color.web("#3b82f6"));
                    Label avText = new Label(item.substring(0, Math.min(2, item.length())).toUpperCase());
                    avText.setStyle("-fx-text-fill: white; -fx-font-size: 9px; -fx-font-weight: bold;");
                    StackPane avWrap = new StackPane(av, avText);
                    
                    Label txt = new Label(item);
                    HBox cell = new HBox(8, avWrap, txt);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(cell);
                }
            }
        });
        userCol.setPrefWidth(160);

        TableColumn<Map<String, String>, String> dateCol = new TableColumn<>("Fecha");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("fecha", "")));
        dateCol.setPrefWidth(130);

        TableColumn<Map<String, String>, String> formatCol = new TableColumn<>("Formato");
        formatCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("formato", "")));
        formatCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label badge = new Label(item);
                    if ("PDF".equalsIgnoreCase(item)) {
                        badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 10.5px;");
                    } else {
                        badge.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 10.5px;");
                    }
                    setGraphic(badge);
                }
            }
        });
        formatCol.setPrefWidth(80);

        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label badge = new Label(item);
                    if ("Completado".equalsIgnoreCase(item)) {
                        badge.setStyle("-fx-background-color: #f0fdf4; -fx-text-fill: #16a34a; -fx-padding: 2 8; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                    } else {
                        badge.setStyle("-fx-background-color: #eff6ff; -fx-text-fill: #2563eb; -fx-padding: 2 8; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11px;");
                    }
                    setGraphic(badge);
                }
            }
        });
        stateCol.setPrefWidth(110);

        TableColumn<Map<String, String>, String> regCol = new TableColumn<>("Registros");
        regCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("registros", "0")));
        regCol.setPrefWidth(80);

        TableColumn<Map<String, String>, String> actCol = new TableColumn<>("");
        actCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Button dl = new Button("📥");
                    dl.getStyleClass().add("action-icon-btn");
                    Button menu = new Button("⋮");
                    menu.getStyleClass().add("action-icon-btn");
                    HBox box = new HBox(8, dl, menu);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
        actCol.setPrefWidth(70);

        tbl.getColumns().addAll(repCol, userCol, dateCol, formatCol, stateCol, regCol, actCol);
        tbl.setItems(allReportesRows);

        return tbl;
    }

    private Map<String, String> createReportRow(String name, String user, String date, String format, String state, String regs) {
        Map<String, String> m = new HashMap<>();
        m.put("reporte", name);
        m.put("usuario", user);
        m.put("fecha", date);
        m.put("formato", format);
        m.put("estado", state);
        m.put("registros", regs);
        return m;
    }

    private void applyFilters() {
        String modulo = cbModulo.getValue();
        String estadoFilter = cbEstado.getValue();

        ObservableList<Map<String, String>> filteredList = FXCollections.observableArrayList();
        for (Map<String, String> row : allReportesRows) {
            boolean matchesModulo = true;
            if (modulo != null && !"Todos los módulos".equalsIgnoreCase(modulo)) {
                String repName = row.getOrDefault("reporte", "").toLowerCase();
                matchesModulo = repName.contains(modulo.toLowerCase());
            }
            boolean matchesEstado = true;
            if (estadoFilter != null && !"Todos los estados".equalsIgnoreCase(estadoFilter)) {
                String stateVal = row.getOrDefault("estado", "").toLowerCase();
                if ("completado".equalsIgnoreCase(estadoFilter)) {
                    matchesEstado = stateVal.contains("completado");
                } else if ("en proceso".equalsIgnoreCase(estadoFilter)) {
                    matchesEstado = stateVal.contains("proceso");
                } else {
                    matchesEstado = stateVal.contains(estadoFilter.toLowerCase());
                }
            }
            if (matchesModulo && matchesEstado) {
                filteredList.add(row);
            }
        }
        tableReportes.setItems(filteredList);
    }

    private void generateReport() {
        String periodo = cbPeriodo.getValue();
        String modulo = cbModulo.getValue();
        String estado = cbEstado.getValue();
        String formato = cbFormato.getValue();

        if (formato == null || "Seleccionar formato".equalsIgnoreCase(formato)) {
            formato = "CSV";
        }

        String collection = "expedientes";
        String moduloName = "Importaciones";
        if ("Documentos".equalsIgnoreCase(modulo)) {
            collection = "documentos";
            moduloName = "Documentos";
        } else if ("Usuarios".equalsIgnoreCase(modulo)) {
            collection = "usuarios";
            moduloName = "Usuarios";
        } else if ("Auditoría".equalsIgnoreCase(modulo)) {
            collection = "auditoria";
            moduloName = "Auditoría";
        }

        final String col = collection;
        final String est = estado;
        final String fmt = formato;
        final String modName = moduloName;

        FxTasks.run(() -> ServiceRegistry.getReporteService().generateAndSaveReport(col, est, fmt, session.getEmail()),
            resJson -> {
                Map<String, String> res = JsonUtil.fields(resJson);
                String fileName = res.get("fileName");
                String recordCount = res.get("recordCount");
                refresh();
                Ui.info("Reporte Generado", "El reporte se ha generado correctamente en el servidor.\nArchivo: reports/" + fileName + "\nFormato: " + fmt + "\nRegistros: " + recordCount);
            },
            ex -> Ui.error("Error al generar reporte", ex.getMessage())
        );
    }

    private void exportReport(String format) {
        String modulo = cbModulo.getValue();
        String collection = "expedientes";
        if ("Documentos".equalsIgnoreCase(modulo)) {
            collection = "documentos";
        } else if ("Usuarios".equalsIgnoreCase(modulo)) {
            collection = "usuarios";
        } else if ("Auditoría".equalsIgnoreCase(modulo)) {
            collection = "auditoria";
        }
        
        File file = Ui.chooseSave(root.getScene().getWindow(), "Guardar reporte", "reporte_" + collection + "." + format);
        if (file == null) return;
        
        final String col = collection;
        FxTasks.run(() -> ServiceRegistry.getReporteService().exportReport(col, session.getEmail()),
            bytes -> {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    out.write(bytes);
                    Ui.info(title(), "Reporte exportado correctamente: " + file.getAbsolutePath());
                } catch (Exception ex) {
                    Ui.error(title(), ex.getMessage());
                }
            },
            ex -> Ui.error(title(), ex.getMessage())
        );
    }

    @Override public String title() { return "Reportes y métricas"; }
    @Override public Parent getRoot() { return scrollPane; }
    @Override
    public void refresh() {
        FxTasks.run(() -> ServiceRegistry.getReporteService().getReportData("todos"), rows -> {
            List<Map<String, String>> safeRows = rows != null ? rows : Collections.emptyList();
            allReportesRows.setAll(safeRows);
            applyFilters();
            updateDashboard(safeRows);
        }, ex -> Ui.error("Reportes", ex.getMessage()));
    }

    private void updateDashboard(List<Map<String, String>> rows) {
        int totalReports = rows.size();
        int csvReports = 0;
        int totalRecords = 0;
        Set<String> types = new LinkedHashSet<>();
        Set<String> users = new LinkedHashSet<>();

        for (Map<String, String> row : rows) {
            String format = row.getOrDefault("formato", "");
            if ("CSV".equalsIgnoreCase(format)) {
                csvReports++;
            }
            totalRecords += parseInt(row.getOrDefault("registros", "0"));
            String type = displayType(row.getOrDefault("tipo", row.getOrDefault("reporte", "")));
            if (!type.isBlank()) {
                types.add(type);
            }
            String user = row.getOrDefault("usuario", "");
            if (!user.isBlank()) {
                users.add(user);
            }
        }

        updateMetricCardText(0, String.valueOf(totalReports));
        updateMetricCardText(1, String.valueOf(csvReports));
        updateMetricCardText(2, String.valueOf(totalRecords));
        updateMetricCardText(3, String.valueOf(types.size()));
        updateMetricCardText(4, String.valueOf(users.size()));

        updateCharts(rows);
    }

    private void updateMetricCardText(int index, String value) {
        if (index < 0 || index >= metricValueLabels.size()) {
            return;
        }
        metricValueLabels.get(index).setText(value);
    }

    private void updateCharts(List<Map<String, String>> rows) {
        Map<String, Integer> byDate = new LinkedHashMap<>();
        Map<String, Integer> byType = new LinkedHashMap<>();
        java.time.format.DateTimeFormatter parser = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        java.time.format.DateTimeFormatter display = java.time.format.DateTimeFormatter.ofPattern("dd/MM");

        for (Map<String, String> row : rows) {
            String fecha = row.getOrDefault("fecha", "");
            String key = fecha;
            try {
                if (fecha != null && fecha.length() >= 16) {
                    key = java.time.LocalDateTime.parse(fecha, parser).toLocalDate().format(display);
                }
            } catch (Exception ignored) {
            }
            byDate.merge(key, parseInt(row.getOrDefault("registros", "0")), Integer::sum);

            String type = displayType(row.getOrDefault("tipo", row.getOrDefault("reporte", "")));
            if (!type.isBlank()) {
                byType.merge(type, 1, Integer::sum);
            }
        }

        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        XYChart.Series<String, Number> lineSeries = new XYChart.Series<>();
        int cumulative = 0;
        for (Map.Entry<String, Integer> entry : byDate.entrySet()) {
            cumulative += entry.getValue();
            barSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            lineSeries.getData().add(new XYChart.Data<>(entry.getKey(), cumulative));
        }
        barChart.getData().setAll(barSeries);
        lineChart.getData().setAll(lineSeries);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : byType.entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        pieChart.setData(pieData);
    }

    private int parseInt(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String displayType(String type) {
        if (type == null || type.isBlank()) {
            return "";
        }
        return switch (type.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "usuarios" -> "Usuarios";
            case "documentos" -> "Documentos";
            case "expedientes", "operaciones" -> "Expedientes";
            case "auditoria" -> "Auditoría";
            default -> Character.toUpperCase(type.charAt(0)) + type.substring(1);
        };
    }
}
