package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.DashboardService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.Ui;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import java.util.stream.Collectors;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.util.*;

public final class DashboardView implements AdminModuleView {
    private final AuthSession session;
    private final java.util.function.Consumer<String> navCallback;
    private final VBox root = new VBox(20);

    // Métricas
    private Label valUsuarios, valImportaciones, valDocumentos, valAlertas;
    private Label trendUsuarios, trendImportaciones, trendDocumentos, trendAlertas;

    // Gráficos
    private BarChart<String, Number> barChart;
    private PieChart donutChart;
    private Label donutTotalLabel;

    // Actividad Reciente
    private final TableView<Map<String, String>> activityTable = new TableView<>();
    private final ObservableList<Map<String, String>> activityRows = FXCollections.observableArrayList();

    public DashboardView(AuthSession session, java.util.function.Consumer<String> navCallback) {
        this.session = session;
        this.navCallback = navCallback;
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(24, 30, 30, 30));
        build();
        refresh();
    }

    private void build() {
        // Header
        Label h1 = Ui.label("Dashboard Operativo", "page-title");
        Label sub = Ui.label("Control central de usuarios, importaciones, documentos y alertas de riesgo.", "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // 1. Fila de Tarjetas de Métricas (HBox)
        HBox metricsGrid = new HBox(16);
        metricsGrid.setAlignment(Pos.CENTER_LEFT);

        // SVG icon paths for each metric
        String usersSvg = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";
        String importSvg = "M20 2H4c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 17H5V5h14v14zm-6-2h2v-4h3l-4-4-4 4h3v4z";
        String docSvg = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
        String alertSvg = "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z";

        HBox card1 = buildMetricCard(usersSvg, "Usuarios activos", "--", "Datos reales del backend", true, "#3b82f6", "#eff6ff");
        HBox card2 = buildMetricCard(importSvg, "Importaciones en proceso", "--", "Datos reales del backend", true, "#10b981", "#ecfdf5");
        HBox card3 = buildMetricCard(docSvg, "Documentos pendientes", "--", "Datos reales del backend", true, "#f59e0b", "#fffbeb");
        HBox card4 = buildMetricCard(alertSvg, "Alertas de riesgo", "--", "Datos reales del backend", true, "#ef4444", "#fef2f2");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);
        metricsGrid.getChildren().addAll(card1, card2, card3, card4);

        // 2. Fila Media: Gráficos
        HBox chartsGrid = new HBox(18);
        VBox.setVgrow(chartsGrid, Priority.ALWAYS);

        // Gráfico de Barras: Actividad de importaciones
        VBox barCard = buildBarChartCard();
        HBox.setHgrow(barCard, Priority.ALWAYS);

        // Gráfico de Donut: Estado de expedientes
        VBox donutCard = buildDonutChartCard();
        donutCard.setPrefWidth(320);

        chartsGrid.getChildren().addAll(barCard, donutCard);

        // 3. Fila Inferior: Actividad Reciente & Accesos Rápidos
        HBox bottomGrid = new HBox(18);
        VBox.setVgrow(bottomGrid, Priority.ALWAYS);

        // Actividad Reciente (Tabla)
        VBox activityCard = buildActivityTableCard();
        HBox.setHgrow(activityCard, Priority.ALWAYS);

        // Accesos Rápidos (Sidebar)
        VBox quickCard = buildQuickAccessCard();
        quickCard.setPrefWidth(300);

        bottomGrid.getChildren().addAll(activityCard, quickCard);

        root.getChildren().addAll(header, metricsGrid, chartsGrid, bottomGrid);
    }

    private HBox buildMetricCard(String svgPath, String title, String val, String trendVal, boolean up, String iconColor, String bgColor) {
        HBox card = new HBox(12);
        card.getStyleClass().addAll("login-card", "metric-card");
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setAlignment(Pos.CENTER_LEFT);

        // SVG icon in colored circle
        SVGPath svgIcon = new SVGPath();
        svgIcon.setContent(svgPath);
        svgIcon.setFill(Color.web(iconColor));
        svgIcon.setScaleX(0.7);
        svgIcon.setScaleY(0.7);

        StackPane iconWrap = new StackPane(svgIcon);
        iconWrap.setPrefSize(48, 48);
        iconWrap.setMinSize(48, 48);
        iconWrap.setMaxSize(48, 48);
        iconWrap.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 50;");

        Label titleLbl = Ui.label(title, "captcha-hint");
        titleLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        Label valLbl = new Label(val);
        valLbl.setStyle("-fx-font-size: 24px; -fx-font-weight: 800; -fx-text-fill: #0f172a;");

        // Guardar referencias a las etiquetas de valor
        if (title.contains("Usuarios")) valUsuarios = valLbl;
        else if (title.contains("Importaciones")) valImportaciones = valLbl;
        else if (title.contains("Documentos")) valDocumentos = valLbl;
        else if (title.contains("Alertas")) valAlertas = valLbl;

        Label trendLbl = new Label(trendVal);
        trendLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        if (title.contains("Usuarios")) trendUsuarios = trendLbl;
        else if (title.contains("Importaciones")) trendImportaciones = trendLbl;
        else if (title.contains("Documentos")) trendDocumentos = trendLbl;
        else if (title.contains("Alertas")) trendAlertas = trendLbl;

        VBox contentBox = new VBox(2, titleLbl, valLbl, trendLbl);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        // Info circle icon (ⓘ) in the upper right
        Label infoIcon = new Label("ⓘ");
        infoIcon.setStyle("-fx-font-size: 14px; -fx-text-fill: #94a3b8; -fx-cursor: hand;");
        VBox infoWrap = new VBox(infoIcon);
        infoWrap.setAlignment(Pos.TOP_RIGHT);

        card.getChildren().addAll(iconWrap, contentBox, infoWrap);
        return card;
    }

    private VBox buildBarChartCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = Ui.label("Actividad de importaciones", "section-title");
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        // Dropdown label on the right
        Label dropdownLbl = new Label("Últimos 7 días \u02C5");
        dropdownLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-background-color: #f1f5f9; " +
                "-fx-padding: 4 10; -fx-background-radius: 6; -fx-cursor: hand;");

        header.getChildren().addAll(titleLbl, Ui.spacer(), dropdownLbl);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        barChart.setPrefHeight(180);
        barChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        barChart.getData().add(series);

        // Estilizar las barras
        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-bar-fill: #2563eb; -fx-background-radius: 4 4 0 0;");
            }
        }

        // Legend text at bottom
        Label legendLabel = new Label("● Importaciones iniciadas");
        legendLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        Circle legendDot = new Circle(4, Color.web("#2563eb"));
        HBox legendBox = new HBox(6, legendDot, new Label("Importaciones iniciadas"));
        legendBox.setAlignment(Pos.CENTER_LEFT);
        legendBox.getChildren().get(1).setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        card.getChildren().addAll(header, barChart, legendBox);
        return card;
    }

    private VBox buildDonutChartCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        Label titleLbl = Ui.label("Estado de expedientes", "section-title");
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        donutChart = new PieChart();
        donutChart.setLegendSide(Side.RIGHT);
        donutChart.setLabelsVisible(false);
        donutChart.setAnimated(false);
        donutChart.setPrefHeight(180);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        donutChart.setData(pieData);

        // Efecto Donut: Círculo blanco superpuesto en el medio
        Circle donutHole = new Circle(40, Color.WHITE);
        donutTotalLabel = new Label("--\nTotal");
        donutTotalLabel.setStyle("-fx-text-alignment: center; -fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        
        StackPane donutStack = new StackPane(donutChart, donutHole, donutTotalLabel);
        VBox.setVgrow(donutStack, Priority.ALWAYS);

        card.getChildren().addAll(titleLbl, donutStack);
        return card;
    }

    private VBox buildActivityTableCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = Ui.label("Actividad reciente", "section-title");
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Button btnViewAll = Ui.button("Ver todas las actividades →", "login-link");
        btnViewAll.setStyle("-fx-font-size: 12px; -fx-padding: 0;");
        btnViewAll.setOnAction(e -> navCallback.accept("Auditoría"));
        header.getChildren().addAll(titleLbl, Ui.spacer(), btnViewAll);

        // Tabla de Actividad Reciente
        activityTable.setItems(activityRows);
        activityTable.getStyleClass().add("premium-admin-table");
        activityTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        activityTable.setPrefHeight(180);

        TableColumn<Map<String, String>, String> dateCol = new TableColumn<>("Fecha");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("fecha", "")));
        dateCol.setPrefWidth(120);

        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("usuario", "")));
        userCol.setPrefWidth(120);

        TableColumn<Map<String, String>, String> actionCol = new TableColumn<>("Acción");
        actionCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("accion", "")));
        actionCol.setPrefWidth(200);

        // Módulo column with colored icon badges
        TableColumn<Map<String, String>, String> moduleCol = new TableColumn<>("Módulo");
        moduleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("modulo", inferModule(data.getValue().getOrDefault("accion", "")))));
        moduleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setGraphic(null);
                } else {
                    String moduleName = item;
                    String iconSvgPath;
                    String badgeColor;
                    String badgeBgColor;

                    switch (moduleName.toLowerCase()) {
                        case "importaciones":
                            iconSvgPath = "M20 2H4c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 17H5V5h14v14z";
                            badgeColor = "#2563eb";
                            badgeBgColor = "#eff6ff";
                            break;
                        case "usuarios":
                            iconSvgPath = "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z";
                            badgeColor = "#8b5cf6";
                            badgeBgColor = "#f5f3ff";
                            break;
                        case "catálogos":
                        case "catalogos":
                            iconSvgPath = "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z";
                            badgeColor = "#10b981";
                            badgeBgColor = "#ecfdf5";
                            break;
                        case "restricciones":
                            iconSvgPath = "M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4z";
                            badgeColor = "#f59e0b";
                            badgeBgColor = "#fffbeb";
                            break;
                        default:
                            iconSvgPath = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z";
                            badgeColor = "#64748b";
                            badgeBgColor = "#f1f5f9";
                            break;
                    }

                    SVGPath moduleIcon = new SVGPath();
                    moduleIcon.setContent(iconSvgPath);
                    moduleIcon.setFill(Color.web(badgeColor));
                    moduleIcon.setScaleX(0.55);
                    moduleIcon.setScaleY(0.55);

                    StackPane iconCircle = new StackPane(moduleIcon);
                    iconCircle.setPrefSize(22, 22);
                    iconCircle.setMinSize(22, 22);
                    iconCircle.setMaxSize(22, 22);
                    iconCircle.setStyle("-fx-background-color: " + badgeBgColor + "; -fx-background-radius: 4;");

                    Label textLbl = new Label(moduleName);
                    textLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: " + badgeColor + "; -fx-font-weight: 600;");

                    HBox badge = new HBox(6, iconCircle, textLbl);
                    badge.setAlignment(Pos.CENTER_LEFT);
                    badge.setStyle("-fx-background-color: " + badgeBgColor + "; -fx-padding: 3 8; -fx-background-radius: 6;");
                    setGraphic(badge);
                }
            }
        });
        moduleCol.setPrefWidth(140);

        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "Completado")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().addAll("role-badge", "badge-green-soft");
                    if ("Fallido".equalsIgnoreCase(item) || "Rechazado".equalsIgnoreCase(item)) {
                        badge.getStyleClass().setAll("role-badge", "badge-red-soft");
                    } else if ("En revisión".equalsIgnoreCase(item) || "Pendiente".equalsIgnoreCase(item)) {
                        badge.getStyleClass().setAll("role-badge", "badge-orange-soft");
                    }
                    setGraphic(badge);
                }
            }
        });
        stateCol.setPrefWidth(90);

        activityTable.getColumns().addAll(dateCol, userCol, actionCol, moduleCol, stateCol);

        card.getChildren().addAll(header, activityTable);
        return card;
    }

    /** Infer module name from the action text */
    private String inferModule(String accion) {
        if (accion == null) return "General";
        String lower = accion.toLowerCase();
        if (lower.contains("importa") || lower.contains("expediente") || lower.contains("embarque")) return "Importaciones";
        if (lower.contains("usuario") || lower.contains("login") || lower.contains("sesión") || lower.contains("acceso")) return "Usuarios";
        if (lower.contains("catálogo") || lower.contains("catalogo") || lower.contains("arancelario") || lower.contains("código")) return "Catálogos";
        if (lower.contains("restricc") || lower.contains("prohib") || lower.contains("riesgo")) return "Restricciones";
        if (lower.contains("document") || lower.contains("archivo")) return "Importaciones";
        return "General";
    }

    private VBox buildQuickAccessCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        Label titleLbl = Ui.label("Accesos rápidos", "section-title");
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        // SVG paths for quick access icons
        String newUserSvg = "M15 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm-9-2V7H4v3H1v2h3v3h2v-3h3v-2H6zm9 4c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z";
        String docSvg = "M14 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z";
        String auditSvg = "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 3c1.93 0 3.5 1.57 3.5 3.5S13.93 13 12 13s-3.5-1.57-3.5-3.5S10.07 6 12 6zm7 13H5v-.23c0-.62.28-1.2.76-1.58C7.47 15.82 9.64 15 12 15s4.53.82 6.24 2.19c.48.38.76.97.76 1.58V19z";
        String catalogSvg = "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z";

        VBox list = new VBox(10);
        Button btnNewUser = buildQuickAccessRow(newUserSvg, "Nuevo usuario", "Crear un nuevo usuario en el sistema");
        btnNewUser.setOnAction(e -> navCallback.accept("Usuarios"));

        Button btnDocs = buildQuickAccessRow(docSvg, "Revisar documentos", "Ver y gestionar documentos pendientes");
        btnDocs.setOnAction(e -> navCallback.accept("Documentos"));

        Button btnAudit = buildQuickAccessRow(auditSvg, "Ver auditoría", "Consultar el registro de actividades");
        btnAudit.setOnAction(e -> navCallback.accept("Auditoría"));

        Button btnCatalog = buildQuickAccessRow(catalogSvg, "Actualizar catálogos", "Sincronizar y actualizar códigos arancelarios");
        btnCatalog.setOnAction(e -> navCallback.accept("Catálogos"));

        list.getChildren().addAll(btnNewUser, btnDocs, btnAudit, btnCatalog);

        card.getChildren().addAll(titleLbl, list);
        return card;
    }

    private Button buildQuickAccessRow(String svgPath, String title, String desc) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("quick-access-btn");
        btn.setCursor(javafx.scene.Cursor.HAND);

        SVGPath svgIcon = new SVGPath();
        svgIcon.setContent(svgPath);
        svgIcon.setFill(Color.web("#2563eb"));
        svgIcon.setScaleX(0.6);
        svgIcon.setScaleY(0.6);

        StackPane iconWrap = new StackPane(svgIcon);
        iconWrap.setPrefSize(38, 38);
        iconWrap.setMinSize(38, 38);
        iconWrap.setMaxSize(38, 38);
        iconWrap.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 50;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e293b;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        VBox textBox = new VBox(1, titleLbl, descLbl);
        textBox.setAlignment(Pos.CENTER_LEFT);

        SVGPath arrow = new SVGPath();
        arrow.setContent("M 10 6 L 16 12 L 10 18");
        arrow.setStroke(Color.web("#94a3b8"));
        arrow.setStrokeWidth(2);
        arrow.setFill(null);

        HBox box = new HBox(12, iconWrap, textBox, Ui.spacer(), arrow);
        box.setAlignment(Pos.CENTER_LEFT);
        btn.setGraphic(box);
        
        return btn;
    }

    @Override
    public String title() { return "Dashboard Operativo"; }
    @Override public Parent getRoot() { return root; }

    @Override
    public void refresh() {
        DashboardService ds = ServiceRegistry.getDashboardService();

        // 1. Cargar Estadísticas del backend
        FxTasks.run(() -> ds.getDashboardStats(), body -> {
            String u = JsonUtil.value(body, "usuariosActivos");
            String i = JsonUtil.value(body, "expedientesAbiertos");
            String d = JsonUtil.value(body, "documentosPendientes");
            String a = JsonUtil.value(body, "alertas");

            if (valUsuarios != null && u != null) valUsuarios.setText(u);
            if (valImportaciones != null && i != null) valImportaciones.setText(i);
            if (valDocumentos != null && d != null) valDocumentos.setText(d);
            if (valAlertas != null && a != null) valAlertas.setText(a);
        }, ex -> {
            System.err.println("Error al cargar estadísticas: " + ex.getMessage());
        });

        // 2. Cargar gráficos reales desde expedientes
        FxTasks.run(() -> ServiceRegistry.getExpedienteService().getAll(), res -> {
            List<Map<String, String>> exps = JsonUtil.objects(res);
            long proc = exps.stream().filter(e -> "EN_PROCESO".equalsIgnoreCase(e.get("estado"))).count();
            long apr = exps.stream().filter(e -> "APROBADO".equalsIgnoreCase(e.get("estado"))).count();
            long obs = exps.stream().filter(e -> "OBSERVADO".equalsIgnoreCase(e.get("estado"))).count();
            long rej = exps.stream().filter(e -> "RECHAZADO".equalsIgnoreCase(e.get("estado"))).count();

            donutChart.getData().setAll(
                new PieChart.Data("Aprobados", apr),
                new PieChart.Data("Observados", obs),
                new PieChart.Data("En proceso", proc),
                new PieChart.Data("Rechazados", rej)
            );

            long total = apr + obs + proc + rej;
            donutTotalLabel.setText(total + "\nTotal");

            java.time.format.DateTimeFormatter parser = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            java.time.format.DateTimeFormatter display = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
            Map<String, Integer> byDate = new LinkedHashMap<>();
            for (Map<String, String> exp : exps) {
                String fecha = exp.getOrDefault("fecha", "");
                String label = fecha;
                try {
                    if (fecha != null && fecha.length() >= 16) {
                        label = java.time.LocalDateTime.parse(fecha, parser).toLocalDate().format(display);
                    }
                } catch (Exception ignored) {
                }
                byDate.merge(label, 1, Integer::sum);
            }
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            for (Map.Entry<String, Integer> entry : byDate.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
            barChart.getData().setAll(series);
        }, ex -> {});

        // 3. Cargar logs de auditoría reales en la tabla
        FxTasks.run(() -> ServiceRegistry.getAuditoriaService().getAll(), res -> {
            List<Map<String, String>> logs = JsonUtil.objects(res);
            Collections.reverse(logs);
            List<Map<String, String>> topLogs = logs.stream().limit(5).collect(Collectors.toList());
            activityRows.setAll(topLogs);
        }, ex -> {});
    }
}
