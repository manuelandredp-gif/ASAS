package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ExpedienteService;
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
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;

import java.util.*;

public final class ExpedientesView extends GenericAdminView {
    private HBox metricsBar;
    private Label valProceso, valRevision, valCompletadas, valObservadas;

    // Paneles inferiores
    private VBox bottomResumen;
    private VBox bottomProgreso;
    private VBox bottomAcciones;

    // Campos de resumen seleccionados
    private Label resOperacion, resProducto, resHsCode, resValor, resOrigen, resUsuario, resAgente, resRegimen, resFecha;
    private Hyperlink resVerMas;
    
    // Contenedores del flujo de progreso
    private HBox flowCircles;
    private VBox flowStepDetails;
    private Label flowStepHeader;

    public ExpedientesView(AuthSession session) {
        super(ServiceRegistry.getExpedienteService(), session, "Importaciones", 
              "Seguimiento y control de operaciones de importación y despacho aduanero.", 
              "EXPEDIENTS", "titulo", "usuario", "estado");
    }

    @Override
    protected void build() {
        metricsBar = new HBox(16);
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(24, 30, 64, 30));

        // Header
        Label h1 = Ui.label("Importaciones", "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // 1. Métricas superiores de importaciones
        buildMetricsBar();

        // 2. Controles de filtro y Tabla
        VBox middleBox = new VBox(12);
        VBox.setVgrow(middleBox, Priority.ALWAYS);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        search.setPromptText("Buscar por operación, producto, usuario o HS code...");
        search.setMaxWidth(360);
        HBox.setHgrow(search, Priority.ALWAYS);

        // Fecha date range picker label
        Label fechaIcon = new Label("📅");
        fechaIcon.setStyle("-fx-font-size: 13px;");
        Label fechaLabel = new Label("Fecha");
        fechaLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        Label fechaRange = new Label("13/05/2025 - 19/05/2025");
        fechaRange.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e293b; -fx-background-color: white; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-padding: 5 10 5 10; -fx-cursor: hand;");
        HBox fechaBox = new HBox(6, fechaIcon, fechaLabel, fechaRange);
        fechaBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> filterState = new ComboBox<>();
        filterState.getItems().addAll("Todos los estados", "En revisión", "En proceso", "Completada", "Observada");
        filterState.getSelectionModel().selectFirst();
        filterState.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        filterState.setOnAction(e -> {
            String sel = filterState.getValue();
            if ("Todos los estados".equals(sel)) {
                table.setItems(rows);
            } else {
                String filterVal = "En proceso".equals(sel) ? "EN_PROCESO" :
                                   "En revisión".equals(sel) ? "OBSERVADO" :
                                   "Completada".equals(sel) ? "APROBADO" : "RECHAZADO";
                table.setItems(rows.filtered(r -> filterVal.equalsIgnoreCase(r.get("estado"))));
            }
        });

        Button btnFiltros = Ui.button("Filtros (2)", "toolbar-button");
        Button btnNueva = Ui.button("Nueva importación", "primary-toolbar-button");
        btnNueva.setDisable(!session.can("EXPEDIENTS:CREATE") || !"DEV".equalsIgnoreCase(ServiceRegistry.getMode()));
        btnNueva.setTooltip(new Tooltip("Disponible solo en modo DEV mientras no exista el alta remota de expedientes."));
        btnNueva.setOnAction(e -> createDialog());

        toolbar.getChildren().addAll(search, fechaBox, filterState, btnFiltros, btnNueva);

        setupTableColumns();
        table.setPrefHeight(300);
        table.setMinHeight(200);

        middleBox.getChildren().addAll(toolbar, table);

        // 3. Fila Inferior de Detalle Seleccionado (3 paneles de HBox)
        HBox bottomBox = new HBox(16);
        bottomBox.setPrefHeight(250);
        bottomBox.setMinHeight(250);

        bottomResumen = buildResumenPanel();
        HBox.setHgrow(bottomResumen, Priority.ALWAYS);

        bottomProgreso = buildProgresoPanel();
        bottomProgreso.setPrefWidth(320);

        bottomAcciones = buildAccionesPanel();
        bottomAcciones.setPrefWidth(260);

        bottomBox.getChildren().addAll(bottomResumen, bottomProgreso, bottomAcciones);

        root.getChildren().addAll(header, metricsBar, middleBox, bottomBox);

        // Al cambiar de selección en la tabla, actualizamos el panel inferior
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateDetails(newVal));

        refresh();
    }

    private void buildMetricsBar() {
        metricsBar.setAlignment(Pos.CENTER_LEFT);
        metricsBar.setPadding(new Insets(6, 0, 6, 0));

        HBox card1 = buildMiniMetric("🟢", "En proceso", "54", "▲ 12.4% vs. ayer", "metric-blue");
        HBox card2 = buildMiniMetric("👁", "En revisión", "98", "▲ 8.7% vs. ayer", "metric-green");
        HBox card3 = buildMiniMetric("✅", "Completadas", "312", "▲ 15.3% vs. ayer", "metric-orange");
        HBox card4 = buildMiniMetric("⚠", "Observadas", "26", "▲ 25.0% vs. ayer", "metric-red");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);

        metricsBar.getChildren().addAll(card1, card2, card3, card4);
    }

    private HBox buildMiniMetric(String icon, String titleText, String val, String trend, String colorClass) {
        HBox card = new HBox(12);
        card.getStyleClass().addAll("login-card", "metric-card");
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 18px;");
        StackPane iconWrap = new StackPane(iconLbl);
        iconWrap.setPrefSize(36, 36);
        iconWrap.setMinSize(36, 36);
        iconWrap.getStyleClass().addAll("avatar-circle-wrap", colorClass);

        // Title row with info icon
        Label titleLbl = Ui.label(titleText, "captcha-hint");
        titleLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        Label infoIcon = new Label("\u24D8"); // ⓘ
        infoIcon.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8; -fx-cursor: hand;");
        HBox titleRow = new HBox(4, titleLbl, Ui.spacer(), infoIcon);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label valLbl = new Label(val);
        valLbl.setStyle("-fx-font-size: 18px; -fx-font-weight: 800; -fx-text-fill: #0f172a;");

        // Trend text
        Label trendLbl = new Label(trend);
        trendLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #10b981; -fx-font-weight: bold;");

        if (titleText.contains("proceso")) valProceso = valLbl;
        else if (titleText.contains("revisión")) valRevision = valLbl;
        else if (titleText.contains("Completadas")) valCompletadas = valLbl;
        else if (titleText.contains("Observadas")) valObservadas = valLbl;

        VBox box = new VBox(2, titleRow, valLbl, trendLbl);
        HBox.setHgrow(box, Priority.ALWAYS);
        card.getChildren().addAll(iconWrap, box);
        return card;
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        table.getStyleClass().add("premium-admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Columna 1: Operación (ID + Fecha)
        TableColumn<Map<String, String>, String> opCol = new TableColumn<>("Operación");
        opCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("id", "")));
        opCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label idLbl = new Label(item);
                    idLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb; -fx-font-size: 12px;");
                    Label dateLbl = new Label("Fecha: 19/05/2025");
                    dateLbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");
                    VBox box = new VBox(2, idLbl, dateLbl);
                    setGraphic(box);
                }
            }
        });
        opCol.setPrefWidth(140);

        // Columna 2: Producto (Icono de Caja + Título + Partida)
        TableColumn<Map<String, String>, String> prodCol = new TableColumn<>("Producto");
        prodCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("titulo", "")));
        prodCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label iconL = new Label("\uD83D\uDCE6"); // 📦
                    iconL.setStyle("-fx-font-size: 16px;");
                    StackPane av = new StackPane(iconL);
                    av.setPrefSize(30, 30);
                    av.setMinSize(30, 30);
                    av.getStyleClass().addAll("avatar-circle-wrap", "av-blue");

                    Label name = new Label(item);
                    name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 12px;");
                    int hash = Math.abs(item.hashCode());
                    String hsCode = hash % 2 == 0 ? "6203.42.01" : "8518.21.01";
                    Label hs = new Label("HS: " + hsCode);
                    hs.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");

                    VBox box = new VBox(1, name, hs);
                    HBox row = new HBox(8, av, box);
                    row.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(row);
                }
            }
        });
        prodCol.setPrefWidth(220);

        // Columna 3: Usuario
        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("usuario", "")));
        userCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-size: 12px; -fx-text-fill: #1e293b;");
                }
            }
        });
        userCol.setPrefWidth(130);

        // Columna 4: Estado
        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(prettyState(item));
                    badge.getStyleClass().addAll("role-badge", badgeStyleClass(item));
                    setGraphic(badge);
                }
            }
        });
        stateCol.setPrefWidth(110);

        // Columna 5: Paso actual
        TableColumn<Map<String, String>, String> stepCol = new TableColumn<>("Paso actual");
        stepCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String st = row.getOrDefault("estado", "");
            String step = "Validación documental\nPaso 4 de 7";
            if ("APROBADO".equalsIgnoreCase(st)) step = "Finalizada\nPaso 7 de 7";
            else if ("RECHAZADO".equalsIgnoreCase(st)) step = "Observación\nPaso 4 de 7";
            else if ("OBSERVADO".equalsIgnoreCase(st)) step = "Atención de obs.\nPaso 5 de 7";
            return new SimpleStringProperty(step);
        });
        stepCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String[] parts = item.split("\n");
                    Label line1 = new Label(parts[0]);
                    line1.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #1e293b; -fx-font-weight: bold;");
                    Label line2 = new Label(parts.length > 1 ? parts[1] : "");
                    line2.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
                    VBox box = new VBox(1, line1, line2);
                    setGraphic(box);
                }
            }
        });
        stepCol.setPrefWidth(160);

        // Columna 6: Tributos (Simulado)
        TableColumn<Map<String, String>, String> tribCol = new TableColumn<>("Tributos");
        tribCol.setCellValueFactory(data -> {
            int hash = Math.abs(data.getValue().getOrDefault("titulo", "").hashCode());
            return new SimpleStringProperty("$" + String.format("%,.2f", (double) (hash % 40000 + 5000)) + " MXN");
        });
        tribCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-size: 12px; -fx-text-fill: #1e293b; -fx-font-weight: bold;");
                }
            }
        });
        tribCol.setPrefWidth(120);

        // Columna 7: Riesgo (Simulado)
        TableColumn<Map<String, String>, String> riskCol = new TableColumn<>("Riesgo");
        riskCol.setCellValueFactory(data -> {
            String st = data.getValue().getOrDefault("estado", "");
            String risk = "Bajo";
            if ("OBSERVADO".equalsIgnoreCase(st)) risk = "Alto";
            else if ("RECHAZADO".equalsIgnoreCase(st)) risk = "Alto";
            else if (Math.abs(st.hashCode()) % 2 == 0) risk = "Medio";
            return new SimpleStringProperty(risk);
        });
        riskCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label lbl = new Label(item);
                    String color = "Alto".equalsIgnoreCase(item) ? "#ef4444" : "Medio".equalsIgnoreCase(item) ? "#f59e0b" : "#10b981";
                    lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px; -fx-text-fill: " + color + ";");
                    setGraphic(lbl);
                }
            }
        });
        riskCol.setPrefWidth(80);

        // Columna 8: Actualizado
        TableColumn<Map<String, String>, String> updatedCol = new TableColumn<>("Actualizado");
        updatedCol.setCellValueFactory(data -> new SimpleStringProperty("19/05/2025\n10:24"));
        updatedCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String[] parts = item.split("\n");
                    Label dateLbl = new Label(parts[0]);
                    dateLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #1e293b;");
                    Label timeLbl = new Label(parts.length > 1 ? parts[1] : "");
                    timeLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
                    VBox box = new VBox(1, dateLbl, timeLbl);
                    setGraphic(box);
                }
            }
        });
        updatedCol.setPrefWidth(100);

        // Columna 9: Acciones (⋮)
        TableColumn<Map<String, String>, String> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setCellValueFactory(data -> new SimpleStringProperty("⋮"));
        actionsCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    MenuButton menuBtn = new MenuButton("⋮");
                    menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; " +
                            "-fx-font-size: 16px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0 4 0 4;");
                    MenuItem miVer = new MenuItem("Ver expediente");
                    MenuItem miPdf = new MenuItem("Descargar PDF");
                    MenuItem miEstado = new MenuItem("Cambiar estado");
                    MenuItem miHistorial = new MenuItem("Historial de cambios");
                    menuBtn.getItems().addAll(miVer, miPdf, miEstado, miHistorial);
                    setGraphic(menuBtn);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        actionsCol.setPrefWidth(70);
        actionsCol.setMaxWidth(70);
        actionsCol.setMinWidth(50);

        table.getColumns().addAll(opCol, prodCol, userCol, stateCol, stepCol, tribCol, riskCol, updatedCol, actionsCol);
    }

    private VBox buildResumenPanel() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        Label titleLbl = Ui.label("Resumen de la importación seleccionada", "section-title");
        titleLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px;");

        // Fila de Contenido
        HBox content = new HBox(16);
        content.setAlignment(Pos.TOP_LEFT);

        // Miniatura de producto mock con badge de operación
        VBox photoBox = new VBox(6);
        photoBox.setAlignment(Pos.CENTER);

        Label prIcon = new Label("\uD83D\uDC54"); // 👔
        prIcon.setStyle("-fx-font-size: 32px;");
        StackPane prFrame = new StackPane(prIcon);
        prFrame.setPrefSize(72, 72);
        prFrame.setMinSize(72, 72);
        prFrame.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 8; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");

        resOperacion = Ui.label("IMP-2025-0198", "field-label");
        resOperacion.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb; -fx-font-size: 11px; " +
                "-fx-background-color: #eff6ff; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");

        photoBox.getChildren().addAll(prFrame, resOperacion);

        // Product details
        VBox prBox = new VBox(4);
        resProducto = Ui.label("Pantalones de mezclilla", "status-text");
        resProducto.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        resHsCode = Ui.label("HS Code: 6203.42.01", "muted-text");
        resHsCode.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        prBox.getChildren().addAll(resProducto, resHsCode);

        // Metadatos divididos en 2 columnas
        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(8);

        resValor = new Label("$120,000.00 USD");
        resOrigen = new Label("China");
        resUsuario = new Label("Maria González");
        resAgente = new Label("Aduanas del Norte S.A. de C.V.");
        resRegimen = new Label("Definitivo de importación");
        resFecha = new Label("19/05/2025");

        grid.add(createDetailCell("Valor en aduana", resValor), 0, 0);
        grid.add(createDetailCell("Origen", resOrigen), 1, 0);
        grid.add(createDetailCell("Usuario responsable", resUsuario), 0, 1);
        grid.add(createDetailCell("Agente aduanal", resAgente), 1, 1);
        grid.add(createDetailCell("Régimen", resRegimen), 0, 2);
        grid.add(createDetailCell("Fecha de operación", resFecha), 1, 2);

        // Ver más información link
        resVerMas = new Hyperlink("Ver más información ↗");
        resVerMas.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 11px; -fx-padding: 4 0 0 0;");

        VBox detailsBox = new VBox(6, prBox, grid, resVerMas);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        content.getChildren().addAll(photoBox, detailsBox);
        card.getChildren().addAll(titleLbl, content);
        return card;
    }

    private VBox createDetailCell(String label, Label value) {
        Label lbl = Ui.label(label, "muted-text");
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        value.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return new VBox(1, lbl, value);
    }

    private VBox buildProgresoPanel() {
        VBox card = new VBox(10);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        Label titleLbl = Ui.label("Progreso de la importación", "section-title");
        titleLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px;");

        // Step header showing "Paso 4 de 7"
        flowStepHeader = new Label("Paso 4 de 7");
        flowStepHeader.setStyle("-fx-font-size: 12px; -fx-text-fill: #2563eb; -fx-font-weight: bold;");

        // Fila de círculos de progreso horizontal (Paso 1 a 7)
        flowCircles = new HBox(4);
        flowCircles.setAlignment(Pos.CENTER);
        flowCircles.setPadding(new Insets(4, 0, 4, 0));
        buildHorizontalProgress(4); // default paso 4

        // Lista de detalles verticales de pasos
        flowStepDetails = new VBox(6);
        buildVerticalProgressDetails(4, false);

        card.getChildren().addAll(titleLbl, flowStepHeader, flowCircles, new Separator(), flowStepDetails);
        return card;
    }

    private void buildHorizontalProgress(int currentStep) {
        flowCircles.getChildren().clear();
        for (int i = 1; i <= 7; i++) {
            Circle c = new Circle(11);
            if (i < currentStep) {
                c.setFill(Color.web("#10b981")); // completed green
            } else if (i == currentStep) {
                c.setFill(Color.web("#2563eb")); // current blue
            } else {
                c.setFill(Color.web("#e2e8f0")); // pending grey
            }
            
            Label l = new Label(i < currentStep ? "✓" : String.valueOf(i));
            l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + (i <= currentStep ? "white;" : "#94a3b8;"));
            
            StackPane node = new StackPane(c, l);
            flowCircles.getChildren().add(node);

            if (i < 7) {
                Line line = new Line(0, 0, 18, 0);
                line.setStroke(Color.web(i < currentStep ? "#10b981" : "#e2e8f0"));
                line.setStrokeWidth(2);
                flowCircles.getChildren().add(line);
            }
        }
    }

    private void buildVerticalProgressDetails(int currentStep, boolean approved) {
        flowStepDetails.getChildren().clear();
        
        String[] stepNames = {"Registro", "Documentación", "Clasificación", "Validación documental",
                "Revisión aduanal", "Pago de tributos", "Liberación"};
        String[] statuses = new String[7];
        for (int i = 0; i < 7; i++) {
            if (i < currentStep - 1) statuses[i] = "Completado";
            else if (i == currentStep - 1) statuses[i] = approved ? "Completado" : "En progreso";
            else statuses[i] = "Pendiente";
        }

        // Show current step detail and next step
        int showFrom = Math.max(0, currentStep - 2);
        int showTo = Math.min(6, currentStep + 1);
        for (int i = showFrom; i <= showTo; i++) {
            String statusColor;
            if ("Completado".equals(statuses[i])) statusColor = "#10b981";
            else if ("En progreso".equals(statuses[i])) statusColor = "#2563eb";
            else statusColor = "#94a3b8";

            String bullet = "Completado".equals(statuses[i]) ? "✓" : "•";
            Label stepTitle = new Label(bullet + " " + stepNames[i]);
            stepTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px; -fx-text-fill: " +
                    ("Pendiente".equals(statuses[i]) ? "#94a3b8;" : "#1e293b;"));
            Label stepStatus = new Label(statuses[i]);
            stepStatus.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " + statusColor + ";");
            HBox stepRow = new HBox(6, stepTitle, Ui.spacer(), stepStatus);
            stepRow.setAlignment(Pos.CENTER_LEFT);
            flowStepDetails.getChildren().add(stepRow);
        }
    }

    private VBox buildAccionesPanel() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        Label titleLbl = Ui.label("Acciones rápidas", "section-title");
        titleLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px;");

        Button btnExp = Ui.button("\uD83D\uDCC1  Ver expediente", "login-primary-button");
        btnExp.setStyle("-fx-pref-height: 36px; -fx-font-size: 12.5px; -fx-background-color: #2563eb; -fx-text-fill: white;");
        btnExp.setMaxWidth(Double.MAX_VALUE);
        btnExp.setOnAction(e -> {
            Map<String, String> row = table.getSelectionModel().getSelectedItem();
            if (row == null) { Ui.warn(title, "Selecciona una importación."); return; }
            Ui.info(title, "Operación: " + row.get("id") + "\nTítulo: " + row.get("titulo") + "\nEstado: " + row.get("estado"));
        });

        Button btnPdf = Ui.button("📄  Exportar Ficha", "login-secondary-button");
        btnPdf.setStyle("-fx-pref-height: 34px; -fx-font-size: 12px; -fx-background-color: white; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-text-fill: #374151;");
        btnPdf.setMaxWidth(Double.MAX_VALUE);
        btnPdf.setOnAction(e -> {
            Map<String, String> row = table.getSelectionModel().getSelectedItem();
            if (row == null) { Ui.warn(title, "Selecciona una importación."); return; }
            
            String id = row.getOrDefault("id", "");
            String prod = row.getOrDefault("titulo", "");
            String user = row.getOrDefault("usuario", "");
            String state = row.getOrDefault("estado", "");
            String hscode = row.getOrDefault("hscode", "");
            
            java.io.File dir = new java.io.File("./reports");
            if (!dir.exists()) dir.mkdirs();
            
            String fileName = "ficha_expediente_" + id + ".txt";
            java.io.File file = new java.io.File(dir, fileName);
            
            try (java.io.FileWriter fw = new java.io.FileWriter(file)) {
                fw.write("=========================================\n");
                fw.write("FICHA TÉCNICA DE EXPEDIENTE: " + id + "\n");
                fw.write("=========================================\n\n");
                fw.write("Producto: " + prod + "\n");
                fw.write("HS Code: " + hscode + "\n");
                fw.write("Usuario responsable: " + user + "\n");
                fw.write("Estado actual: " + state + "\n");
                fw.write("Fecha de exportación: " + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n\n");
                fw.write("=========================================\n");
                fw.write("ImportEase Admin Desktop - Modo DEV\n");
            } catch (Exception ex) {
                Ui.error("Error al exportar ficha", ex.getMessage());
                return;
            }
            Ui.info("Exportar Ficha", "La ficha técnica del expediente se ha exportado correctamente en:\nreports/" + fileName);
        });

        // Cambiar estado with dropdown chevron
        Button btnState = Ui.button("⚙  Cambiar estado  ˅", "login-secondary-button");
        btnState.setStyle("-fx-pref-height: 34px; -fx-font-size: 12px; -fx-background-color: white; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-text-fill: #374151;");
        btnState.setMaxWidth(Double.MAX_VALUE);
        btnState.setOnAction(e -> changeStatus());

        Button btnHistorial = Ui.button("🕒  Historial de cambios", "login-secondary-button");
        btnHistorial.setStyle("-fx-pref-height: 34px; -fx-font-size: 12px; -fx-background-color: white; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-text-fill: #374151;");
        btnHistorial.setMaxWidth(Double.MAX_VALUE);
        btnHistorial.setOnAction(e -> {
            Map<String, String> row = table.getSelectionModel().getSelectedItem();
            if (row == null) { Ui.warn(title, "Selecciona una importación."); return; }
            String expId = row.get("id");
            
            FxTasks.run(() -> ServiceRegistry.getAuditoriaService().getAll(),
                logsJson -> {
                    List<Map<String, String>> logs = JsonUtil.objects(logsJson);
                    StringBuilder sb = new StringBuilder();
                    for (Map<String, String> log : logs) {
                        String action = log.getOrDefault("accion", "");
                        if (action.contains(expId)) {
                            sb.append("[").append(log.getOrDefault("fecha", "")).append("] ")
                              .append(log.getOrDefault("usuario", "")).append(": ")
                              .append(action).append("\n");
                        }
                    }
                    if (sb.length() == 0) {
                        sb.append("No se registran cambios auditados para este expediente.");
                    }
                    Ui.info("Historial de Cambios", "Historial para " + expId + ":\n\n" + sb.toString());
                },
                ex -> Ui.error("Historial de Cambios", ex.getMessage())
            );
        });

        card.getChildren().addAll(titleLbl, btnExp, btnPdf, btnState, btnHistorial);
        return card;
    }

    private void updateDetails(Map<String, String> row) {
        if (row == null) return;
        
        String id = row.getOrDefault("id", "");
        String prod = row.getOrDefault("titulo", "");
        String user = row.getOrDefault("usuario", "");
        String state = row.getOrDefault("estado", "");

        resOperacion.setText(id);
        resProducto.setText(prod);
        resHsCode.setText("HS Code: " + (Math.abs(prod.hashCode()) % 2 == 0 ? "6203.42.01" : "8518.21.01"));
        resUsuario.setText(user);

        int hash = Math.abs(prod.hashCode());
        resValor.setText("$" + String.format("%,.2f", (double) (hash % 150000 + 10000)) + " USD");
        resOrigen.setText(hash % 3 == 0 ? "China" : hash % 3 == 1 ? "Estados Unidos" : "Alemania");
        resAgente.setText(hash % 2 == 0 ? "Aduanas del Norte S.A. de C.V." : "Despachos Globales S.A.C.");

        boolean approved = "APROBADO".equalsIgnoreCase(state);
        int currentStep = approved ? 7 : "OBSERVADO".equalsIgnoreCase(state) ? 5 : "RECHAZADO".equalsIgnoreCase(state) ? 4 : 4;
        
        flowStepHeader.setText("Paso " + currentStep + " de 7");
        buildHorizontalProgress(currentStep);
        buildVerticalProgressDetails(currentStep, approved);
    }

    private void changeStatus() {
        Map<String, String> row = table.getSelectionModel().getSelectedItem();
        if (row == null) { Ui.warn(title, "Selecciona una importación."); return; }
        String id = idOf(row);
        
        List<String> states = List.of("EN_PROCESO", "APROBADO", "OBSERVADO", "RECHAZADO");
        
        Ui.prompt("Cambiar estado", "Nuevo estado administrativo (EN_PROCESO, APROBADO, OBSERVADO, RECHAZADO)", row.getOrDefault("estado", "EN_PROCESO")).ifPresent(stateInput -> {
            String state = stateInput.trim().toUpperCase();
            if (!states.contains(state)) {
                Ui.warn(title, "Estado inválido. Debe ser uno de: EN_PROCESO, APROBADO, OBSERVADO, RECHAZADO.");
                return;
            }
            
            String obs = "";
            if ("OBSERVADO".equals(state)) {
                Optional<String> obsOpt = Ui.prompt("Observación del expediente", "Escriba el motivo de la observación (obligatorio):", "Se detectaron discrepancias documentales.");
                if (obsOpt.isEmpty() || obsOpt.get().trim().isEmpty()) {
                    Ui.warn(title, "Se requiere una observación cuando el estado es OBSERVADO.");
                    return;
                }
                obs = obsOpt.get().trim();
            }
            
            if ("APROBADO".equals(state) || "RECHAZADO".equals(state)) {
                String verb = "APROBADO".equals(state) ? "finalizar/aprobar" : "cancelar/rechazar";
                if (!Ui.confirm("Confirmar Cambio de Estado", "¿Está seguro de que desea " + verb + " esta importación?")) {
                    return;
                }
            }
            
            final String finalState = state;
            final String finalObs = obs;
            ExpedienteService expService = (ExpedienteService) service;
            
            FxTasks.runVoid(() -> {
                expService.updateEstado(id, finalState);
                if (!finalObs.isEmpty()) {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("observacion", finalObs);
                    expService.update(id, JsonUtil.json(updates));
                }
            }, () -> { 
                Ui.info(title, "Estado del expediente actualizado."); 
                refresh(); 
            }, ex -> Ui.error(title, ex.getMessage()));
        });
    }

    @Override
    protected void onDataLoaded() {
        PlatformImpl_runLaterSafe(() -> {
            long proc = rows.stream().filter(r -> "EN_PROCESO".equalsIgnoreCase(r.get("estado"))).count();
            long apr = rows.stream().filter(r -> "APROBADO".equalsIgnoreCase(r.get("estado"))).count();
            long obs = rows.stream().filter(r -> "OBSERVADO".equalsIgnoreCase(r.get("estado"))).count();
            long rej = rows.stream().filter(r -> "RECHAZADO".equalsIgnoreCase(r.get("estado"))).count();

            if (valProceso != null) valProceso.setText(String.valueOf(proc));
            if (valRevision != null) valRevision.setText(String.valueOf(obs));
            if (valCompletadas != null) valCompletadas.setText(String.valueOf(apr));
            if (valObservadas != null) valObservadas.setText(String.valueOf(rej));

            if (!rows.isEmpty() && table.getSelectionModel().getSelectedItem() == null) {
                table.getSelectionModel().selectFirst();
            }
        });
    }

    private void PlatformImpl_runLaterSafe(Runnable r) {
        if (javafx.application.Platform.isFxApplicationThread()) {
            r.run();
        } else {
            javafx.application.Platform.runLater(r);
        }
    }

    private String prettyState(String state) {
        if (state == null) return "";
        return switch (state) {
            case "EN_PROCESO" -> "En proceso";
            case "APROBADO" -> "Completada";
            case "OBSERVADO" -> "En revisión";
            case "RECHAZADO" -> "Observada";
            default -> state;
        };
    }

    private String badgeStyleClass(String state) {
        return switch (state) {
            case "EN_PROCESO" -> "badge-blue-soft";
            case "APROBADO" -> "badge-green-soft";
            case "OBSERVADO" -> "badge-orange-soft";
            default -> "badge-red-soft";
        };
    }
}
