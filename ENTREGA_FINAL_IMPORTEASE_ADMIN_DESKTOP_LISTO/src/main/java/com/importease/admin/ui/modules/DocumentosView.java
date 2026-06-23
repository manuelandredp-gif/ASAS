package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.DocumentoService;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.Ui;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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

public final class DocumentosView extends GenericAdminView {
    private HBox metricsBar;
    private Label valPendientes, valAprobados, valObservados, valRechazados;

    // SplitPane principal
    private SplitPane splitPane;

    // Panel de Previsualización Derecho
    private VBox previewBox;
    private Label previewTitle;
    private Label previewStateBadge;
    private ScrollPane docViewport;

    // Detalles del documento
    private Label detOperacion, detTipo, detFecha, detTamano, detCargadoPor, detRevisor;

    // Bloque de comentarios
    private VBox commentsCard;
    private Label commRevisor, commFecha, commEstado, commText;
    private Hyperlink commHistorial;

    // Botones de acción
    private Button btnAprobar, btnObservar, btnRechazar, btnDescargar;

    // Pagination
    private Label paginationInfo;

    public DocumentosView(AuthSession session) {
        super(ServiceRegistry.getDocumentoService(), session, "Documentos", 
              "Revisión documental: aprobación, observación y descarga física de archivos vinculados.", 
              "DOCUMENTS", "nombre", "tipo", "estado", "observacion");
    }

    @Override
    protected void build() {
        metricsBar = new HBox(16);
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(24, 30, 64, 30));

        // Header
        Label h1 = Ui.label("Documentos", "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // 1. Métricas superiores
        buildMetricsBar();

        // 2. SplitPane principal
        splitPane = new SplitPane();
        splitPane.getStyleClass().add("premium-split-pane");
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // Izquierda: Tabla y controles de búsqueda
        VBox leftBox = new VBox(12);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        search.setPromptText("Buscar por documento, operación o tipo...");
        search.setMaxWidth(300);
        HBox.setHgrow(search, Priority.ALWAYS);

        // Tipo filter dropdown
        Label tipoLbl = new Label("Tipo:");
        tipoLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        ComboBox<String> filterType = new ComboBox<>();
        filterType.getItems().addAll("Todos los tipos", "Factura comercial", "Lista de empaque", "Certificado de origen", "Documento de Transporte");
        filterType.getSelectionModel().selectFirst();
        filterType.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        filterType.setOnAction(e -> {
            String val = filterType.getValue();
            if ("Todos los tipos".equals(val)) {
                table.setItems(rows);
            } else {
                table.setItems(rows.filtered(r -> val.equalsIgnoreCase(r.get("tipo"))));
            }
            updatePaginationInfo();
        });
        HBox tipoBox = new HBox(4, tipoLbl, filterType);
        tipoBox.setAlignment(Pos.CENTER_LEFT);

        // Estado filter dropdown
        Label estadoLbl = new Label("Estado:");
        estadoLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        ComboBox<String> filterEstado = new ComboBox<>();
        filterEstado.getItems().addAll("Todos los estados", "Pendiente", "Aprobado", "Observado", "Rechazado");
        filterEstado.getSelectionModel().selectFirst();
        filterEstado.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        filterEstado.setOnAction(e -> {
            String val = filterEstado.getValue();
            if ("Todos los estados".equals(val)) {
                table.setItems(rows);
            } else {
                String stateKey = val.toUpperCase();
                table.setItems(rows.filtered(r -> stateKey.equalsIgnoreCase(r.get("estado"))));
            }
            updatePaginationInfo();
        });
        HBox estadoBox = new HBox(4, estadoLbl, filterEstado);
        estadoBox.setAlignment(Pos.CENTER_LEFT);

        Button btnFiltros = Ui.button("Filtros", "toolbar-button");
        toolbar.getChildren().addAll(search, tipoBox, estadoBox, btnFiltros);

        setupTableColumns();
        table.setPrefHeight(350);
        table.setMinHeight(200);

        // Pagination footer
        HBox pagination = buildPaginationBar();

        leftBox.getChildren().addAll(toolbar, table, pagination);

        // Derecha: Panel de revisión y previsualización
        VBox rightBox = buildReviewPanel();
        ScrollPane rightScroll = new ScrollPane(rightBox);
        rightScroll.setFitToWidth(true);
        rightScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rightScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        splitPane.getItems().addAll(leftBox, rightScroll);
        splitPane.setDividerPositions(0.55); // 55% tabla, 45% revisión

        root.getChildren().addAll(header, metricsBar, splitPane);

        // Actualizar revisión al cambiar selección
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateDocumentDetails(newVal));

        refresh();
    }

    private void buildMetricsBar() {
        metricsBar.setAlignment(Pos.CENTER_LEFT);
        metricsBar.setPadding(new Insets(6, 0, 6, 0));

        HBox card1 = buildMiniMetric("\uD83D\uDCC4", "Pendientes", "78", "\u25B2 15.3% vs. ayer", "metric-orange");
        HBox card2 = buildMiniMetric("\u2705", "Aprobados", "342", "\u25B2 8.7% vs. ayer", "metric-green");
        HBox card3 = buildMiniMetric("\uD83D\uDC41", "Observados", "54", "\u25B2 4.2% vs. ayer", "metric-blue");
        HBox card4 = buildMiniMetric("\u274C", "Rechazados", "24", "\u25B2 12.0% vs. ayer", "metric-red");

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

        if (titleText.contains("Pendientes")) valPendientes = valLbl;
        else if (titleText.contains("Aprobados")) valAprobados = valLbl;
        else if (titleText.contains("Observados")) valObservados = valLbl;
        else if (titleText.contains("Rechazados")) valRechazados = valLbl;

        VBox box = new VBox(2, titleRow, valLbl, trendLbl);
        HBox.setHgrow(box, Priority.ALWAYS);
        card.getChildren().addAll(iconWrap, box);
        return card;
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        table.getStyleClass().add("premium-admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Documento (Icono PDF + Nombre + Tamaño)
        TableColumn<Map<String, String>, String> docCol = new TableColumn<>("Documento");
        docCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("nombre", "")));
        docCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    boolean isExcel = item.endsWith(".xlsx") || item.endsWith(".xls");
                    Label iconL = new Label(isExcel ? "\uD83D\uDCCA" : "\uD83D\uDCC4"); // 📊 or 📄
                    iconL.setStyle("-fx-font-size: 14px;");
                    StackPane iconWrap = new StackPane(iconL);
                    iconWrap.setPrefSize(26, 26);
                    iconWrap.setMinSize(26, 26);
                    iconWrap.getStyleClass().addAll("avatar-circle-wrap", isExcel ? "av-green" : "av-blue");

                    Label name = new Label(item);
                    name.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 12px;");
                    Label size = new Label(isExcel ? "82 KB" : "248 KB");
                    size.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");

                    VBox vbox = new VBox(1, name, size);
                    HBox row = new HBox(8, iconWrap, vbox);
                    row.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(row);
                }
            }
        });
        docCol.setPrefWidth(200);

        // Operación (Código clickable)
        TableColumn<Map<String, String>, String> opCol = new TableColumn<>("Operación");
        opCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("expedienteId", "IMP-2025-0198")));
        opCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Hyperlink link = new Hyperlink(item);
                    link.setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold; -fx-padding: 0; -fx-font-size: 12px;");
                    setGraphic(link);
                }
            }
        });
        opCol.setPrefWidth(120);

        // Tipo
        TableColumn<Map<String, String>, String> typeCol = new TableColumn<>("Tipo");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("tipo", "")));
        typeCol.setCellFactory(col -> new TableCell<>() {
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
        typeCol.setPrefWidth(140);

        // Estado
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
        stateCol.setPrefWidth(100);

        // Fecha + time
        TableColumn<Map<String, String>, String> dateCol = new TableColumn<>("Fecha");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty("19/05/2025 10:24"));
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-size: 11.5px; -fx-text-fill: #1e293b;");
                }
            }
        });
        dateCol.setPrefWidth(120);

        // Usuario
        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String user = row.getOrDefault("usuario", "");
            if (user.isEmpty()) {
                int h = Math.abs(row.getOrDefault("nombre", "").hashCode());
                user = h % 3 == 0 ? "María González" : h % 3 == 1 ? "Carlos Ruiz" : "Ana López";
            }
            return new SimpleStringProperty(user);
        });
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
        userCol.setPrefWidth(120);

        table.getColumns().addAll(docCol, opCol, typeCol, stateCol, dateCol, userCol);
    }

    private HBox buildPaginationBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(8, 0, 4, 0));

        paginationInfo = new Label("Mostrando 1 a 8 de 198 documentos");
        paginationInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Pagination buttons
        Button btnFirst = new Button("\u00AB");
        Button btnPrev = new Button("<");
        Button btn1 = new Button("1");
        Button btn2 = new Button("2");
        Button btn3 = new Button("3");
        Label dots = new Label("...");
        dots.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        Button btn25 = new Button("25");
        Button btnNext = new Button(">");
        Button btnLast = new Button("\u00BB");

        String pageBtnStyle = "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 4; " +
                "-fx-min-width: 30; -fx-min-height: 28; -fx-font-size: 11px; -fx-cursor: hand; -fx-text-fill: #374151;";
        String activePageStyle = "-fx-background-color: #2563eb; -fx-border-color: #2563eb; -fx-border-radius: 4; " +
                "-fx-min-width: 30; -fx-min-height: 28; -fx-font-size: 11px; -fx-cursor: hand; -fx-text-fill: white;";

        btnFirst.setStyle(pageBtnStyle);
        btnPrev.setStyle(pageBtnStyle);
        btn1.setStyle(activePageStyle);
        btn2.setStyle(pageBtnStyle);
        btn3.setStyle(pageBtnStyle);
        btn25.setStyle(pageBtnStyle);
        btnNext.setStyle(pageBtnStyle);
        btnLast.setStyle(pageBtnStyle);

        HBox pagesBox = new HBox(4, btnFirst, btnPrev, btn1, btn2, btn3, dots, btn25, btnNext, btnLast);
        pagesBox.setAlignment(Pos.CENTER);

        bar.getChildren().addAll(paginationInfo, spacer, pagesBox);
        return bar;
    }

    private VBox buildReviewPanel() {
        VBox container = new VBox(10);
        container.getStyleClass().add("login-card");
        container.setPadding(new Insets(16));

        // Header del Panel: Nombre de Archivo, Estado y Close
        HBox headerBox = new HBox(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        previewTitle = Ui.label("Factura_FAC-000123.pdf", "section-title");
        previewTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 14px;");

        previewStateBadge = new Label("Pendiente");
        previewStateBadge.getStyleClass().addAll("role-badge", "badge-orange-soft");

        Button btnClose = new Button("\u2715");
        btnClose.setStyle("-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-font-size: 14px; -fx-cursor: hand;");

        headerBox.getChildren().addAll(previewTitle, previewStateBadge, Ui.spacer(), btnClose);

        // Viewport del documento (Previsualización simulada de factura)
        docViewport = new ScrollPane(buildInvoiceMockup());
        docViewport.setFitToWidth(true);
        docViewport.setPrefHeight(200);
        docViewport.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        // Barra de herramientas de preview (Zoom, expandir, descargar)
        HBox docTools = new HBox(10);
        docTools.setAlignment(Pos.CENTER);
        docTools.setPadding(new Insets(4, 0, 4, 0));
        
        Button btnZoomOut = new Button("-");
        btnZoomOut.setStyle("-fx-background-color: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 4; " +
                "-fx-min-width: 28; -fx-min-height: 26; -fx-cursor: hand;");
        Label lblZoom = new Label("100%");
        lblZoom.setStyle("-fx-font-size: 11px; -fx-text-fill: #374151; -fx-font-weight: bold;");
        Button btnZoomIn = new Button("+");
        btnZoomIn.setStyle("-fx-background-color: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 4; " +
                "-fx-min-width: 28; -fx-min-height: 26; -fx-cursor: hand;");

        Region zoomSpacer = new Region();
        HBox.setHgrow(zoomSpacer, Priority.ALWAYS);

        Button btnExpand = new Button("\u2922"); // expand icon ⤢
        btnExpand.setStyle("-fx-background-color: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 4; " +
                "-fx-min-width: 28; -fx-min-height: 26; -fx-cursor: hand; -fx-font-size: 12px;");
        Button btnDownloadSmall = new Button("\u2913"); // download icon ⤓
        btnDownloadSmall.setStyle("-fx-background-color: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 4; " +
                "-fx-min-width: 28; -fx-min-height: 26; -fx-cursor: hand; -fx-font-size: 12px;");

        docTools.getChildren().addAll(btnZoomOut, lblZoom, btnZoomIn, zoomSpacer, btnExpand, btnDownloadSmall);

        // Metadatos
        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(6);
        detOperacion = new Label("IMP-2025-0198");
        detTipo = new Label("Factura comercial");
        detFecha = new Label("19/05/2025 10:24");
        detTamano = new Label("248 KB");
        detCargadoPor = new Label("María González");
        detRevisor = new Label("Juan Pérez");

        grid.add(createDetailCell("Operación", detOperacion), 0, 0);
        grid.add(createDetailCell("Tipo", detTipo), 1, 0);
        grid.add(createDetailCell("Fecha de carga", detFecha), 2, 0);
        grid.add(createDetailCell("Tamaño", detTamano), 0, 1);
        grid.add(createDetailCell("Cargado por", detCargadoPor), 1, 1);
        grid.add(createDetailCell("Revisor asignado", detRevisor), 2, 1);

        // Section separator
        Separator sep1 = new Separator();

        // Comentarios del Revisor section header
        Label commSectionTitle = new Label("Comentarios del revisor");
        commSectionTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 12px; -fx-text-fill: #1e293b;");

        commentsCard = new VBox(8);
        commentsCard.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-padding: 10;");

        // Reviewer avatar, name, date, badge
        Label avatarLbl = new Label("JP");
        avatarLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: white;");
        StackPane avatar = new StackPane(avatarLbl);
        avatar.setPrefSize(26, 26);
        avatar.setMinSize(26, 26);
        avatar.setStyle("-fx-background-color: #2563eb; -fx-background-radius: 13;");

        commRevisor = new Label("Juan Pérez");
        commRevisor.setStyle("-fx-font-weight: bold; -fx-font-size: 11.5px;");
        commFecha = new Label("19/05/2025 11:05");
        commFecha.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");
        commEstado = new Label("Observado");
        commEstado.getStyleClass().addAll("role-badge", "badge-orange-soft");
        HBox commHeader = new HBox(6, avatar, commRevisor, commFecha, Ui.spacer(), commEstado);
        commHeader.setAlignment(Pos.CENTER_LEFT);

        commText = new Label("Falta el sello del emisor en la esquina inferior derecha.");
        commText.setWrapText(true);
        commText.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #334155;");

        commentsCard.getChildren().addAll(commHeader, commText);

        // Ver historial de comentarios expandable link
        commHistorial = new Hyperlink("Ver historial de comentarios (1) \u02C5");
        commHistorial.setStyle("-fx-text-fill: #2563eb; -fx-font-size: 11px;");

        // Botonera de Acción with icons
        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(4, 0, 0, 0));

        btnAprobar = Ui.button("\u2713 Aprobar", "primary-toolbar-button");
        btnAprobar.setStyle("-fx-background-color: #10b981; -fx-pref-height: 34px; -fx-font-size: 12px; " +
                "-fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
        btnAprobar.setOnAction(e -> executeDocAction("aprobar"));

        btnObservar = Ui.button("\u2295 Observar", "primary-toolbar-button");
        btnObservar.setStyle("-fx-background-color: #2563eb; -fx-pref-height: 34px; -fx-font-size: 12px; " +
                "-fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
        btnObservar.setOnAction(e -> executeDocAction("observar"));

        btnRechazar = Ui.button("\u2717 Rechazar", "primary-toolbar-button");
        btnRechazar.setStyle("-fx-background-color: #ef4444; -fx-pref-height: 34px; -fx-font-size: 12px; " +
                "-fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
        btnRechazar.setOnAction(e -> executeDocAction("rechazar"));

        btnDescargar = Ui.button("\u2193 Descargar", "toolbar-button");
        btnDescargar.setStyle("-fx-pref-height: 34px; -fx-font-size: 12px; -fx-background-color: #f1f5f9; " +
                "-fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-text-fill: #374151; -fx-cursor: hand;");
        btnDescargar.setOnAction(e -> Ui.info(title(), "Descarga de documento iniciada."));

        HBox.setHgrow(btnAprobar, Priority.ALWAYS);
        HBox.setHgrow(btnObservar, Priority.ALWAYS);
        HBox.setHgrow(btnRechazar, Priority.ALWAYS);
        HBox.setHgrow(btnDescargar, Priority.ALWAYS);
        btnAprobar.setMaxWidth(Double.MAX_VALUE);
        btnObservar.setMaxWidth(Double.MAX_VALUE);
        btnRechazar.setMaxWidth(Double.MAX_VALUE);
        btnDescargar.setMaxWidth(Double.MAX_VALUE);
        actions.getChildren().addAll(btnAprobar, btnObservar, btnRechazar, btnDescargar);

        container.getChildren().addAll(headerBox, docViewport, docTools, grid, sep1, commSectionTitle, commentsCard, commHistorial, actions);
        return container;
    }

    private VBox createDetailCell(String label, Label value) {
        Label lbl = Ui.label(label, "muted-text");
        lbl.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #64748b;");
        value.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return new VBox(1, lbl, value);
    }

    private VBox buildInvoiceMockup() {
        VBox sheet = new VBox(8);
        sheet.setStyle("-fx-background-color: white; -fx-padding: 18;");

        HBox headerLine = new HBox(8);
        headerLine.setAlignment(Pos.CENTER_LEFT);
        Label company = new Label("EMPRESA S.A. DE C.V.");
        company.setStyle("-fx-font-weight: 800; -fx-font-size: 11px; -fx-text-fill: #1e293b;");
        Label docType = new Label("FACTURA");
        docType.setStyle("-fx-font-weight: 800; -fx-font-size: 11px; -fx-text-fill: #64748b;");
        headerLine.getChildren().addAll(company, Ui.spacer(), docType);

        Separator s1 = new Separator();

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(4);
        grid.add(new Label("Fecha: 19/05/2025"), 0, 0);
        grid.add(new Label("Factura N\u00B0: FAC-000123"), 1, 0);
        grid.add(new Label("Cliente: ImportEase Admin"), 0, 1);
        grid.add(new Label("Origen: China"), 1, 1);

        for (var node : grid.getChildren()) {
            node.setStyle("-fx-font-size: 8.5px; -fx-text-fill: #475569;");
        }

        TableView<String[]> items = new TableView<>();
        items.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        items.setPrefHeight(60);
        items.setStyle("-fx-font-size: 8px; -fx-background-color: transparent;");

        TableColumn<String[], String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[0]));
        TableColumn<String[], String> colQty = new TableColumn<>("Cant.");
        colQty.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[1]));
        TableColumn<String[], String> colVal = new TableColumn<>("Total");
        colVal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[2]));

        items.getColumns().addAll(colDesc, colQty, colVal);
        items.setItems(FXCollections.observableArrayList(
            new String[]{"Pantalones de mezclilla Slim Fit", "1000", "$18,500.00"},
            new String[]{"Chaquetas Denim Premium", "500", "$22,000.00"}
        ));

        HBox totalBox = new HBox(8);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        Label total = new Label("TOTAL: $40,500.00 USD");
        total.setStyle("-fx-font-weight: bold; -fx-font-size: 9.5px; -fx-text-fill: #0f172a;");
        totalBox.getChildren().add(total);

        sheet.getChildren().addAll(headerLine, s1, grid, items, totalBox);
        return sheet;
    }

    private void updateDocumentDetails(Map<String, String> row) {
        if (row == null) return;

        String name = row.getOrDefault("nombre", "");
        String state = row.getOrDefault("estado", "PENDIENTE");
        String type = row.getOrDefault("tipo", "");
        String obs = row.getOrDefault("observacion", "");
        String opId = row.getOrDefault("expedienteId", "IMP-2025-0198");

        previewTitle.setText(name);
        previewStateBadge.setText(prettyState(state));
        
        // actualiza badge
        previewStateBadge.getStyleClass().clear();
        previewStateBadge.getStyleClass().addAll("role-badge", badgeStyleClass(state));

        detOperacion.setText(opId);
        detTipo.setText(type);
        detTamano.setText(name.endsWith(".xlsx") || name.endsWith(".xls") ? "82 KB" : "248 KB");

        if (obs == null || obs.isBlank()) {
            commentsCard.setVisible(false);
            commentsCard.setManaged(false);
            commHistorial.setVisible(false);
            commHistorial.setManaged(false);
        } else {
            commentsCard.setVisible(true);
            commentsCard.setManaged(true);
            commHistorial.setVisible(true);
            commHistorial.setManaged(true);
            commEstado.setText(prettyState(state));
            commEstado.getStyleClass().clear();
            commEstado.getStyleClass().addAll("role-badge", badgeStyleClass(state));
            commText.setText(obs);
        }

        // Desactivar o activar botones de acuerdo a permisos y estado
        boolean isPend = "PENDIENTE".equalsIgnoreCase(state) || "OBSERVADO".equalsIgnoreCase(state);
        btnAprobar.setDisable(!session.can("DOCUMENTS:APPROVE") || !isPend);
        btnObservar.setDisable(!session.can("DOCUMENTS:OBSERVE") || !isPend);
        btnRechazar.setDisable(!session.can("DOCUMENTS:REJECT") || !isPend);
    }

    private void updatePaginationInfo() {
        int count = table.getItems().size();
        int showing = Math.min(count, 8);
        paginationInfo.setText("Mostrando 1 a " + showing + " de " + count + " documentos");
    }

    private void executeDocAction(String actionType) {
        Map<String, String> row = table.getSelectionModel().getSelectedItem();
        if (row == null) { Ui.warn(title, "Selecciona un documento."); return; }
        String id = idOf(row);
        DocumentoService docService = (DocumentoService) service;

        if ("APROBADO".equalsIgnoreCase(row.get("estado"))) {
            Ui.warn(title, "El documento ya está aprobado.");
            return;
        }

        if ("aprobar".equals(actionType)) {
            if (Ui.confirm("Aprobar Documento", "¿Está seguro de que desea aprobar el documento " + row.get("nombre") + "?")) {
                FxTasks.runVoid(() -> docService.aprobar(id), () -> {
                    Ui.info(title, "Documento aprobado correctamente.");
                    refresh();
                }, ex -> Ui.error(title, ex.getMessage()));
            }
        } else if ("rechazar".equals(actionType)) {
            Ui.prompt("Rechazar documento", "Escribe el motivo del rechazo", "El documento no cumple con los requisitos mínimos o está incompleto.").ifPresent(motivo -> {
                if (motivo.trim().isEmpty()) {
                    Ui.warn(title, "Se requiere especificar un motivo para rechazar.");
                    return;
                }
                FxTasks.runVoid(() -> {
                    String escaped = motivo.replace("\"", "\\\"");
                    String json = "{\"estado\":\"RECHAZADO\",\"observacion\":\"" + escaped + "\"}";
                    docService.update(id, json);
                }, () -> {
                    Ui.info(title, "Documento rechazado con motivo.");
                    refresh();
                }, ex -> Ui.error(title, ex.getMessage()));
            });
        } else if ("observar".equals(actionType)) {
            Ui.prompt("Observar documento", "Escribe la observación para el usuario", "Falta el sello del emisor en la esquina inferior derecha.").ifPresent(obs -> {
                if (obs.trim().isEmpty()) {
                    Ui.warn(title, "Se requiere especificar un motivo para observar.");
                    return;
                }
                FxTasks.runVoid(() -> docService.observar(id, obs), () -> {
                    Ui.info(title, "Documento observado.");
                    refresh();
                }, ex -> Ui.error(title, ex.getMessage()));
            });
        }
    }

    @Override
    protected void onDataLoaded() {
        PlatformImpl_runLaterSafe(() -> {
            long pend = rows.stream().filter(r -> "PENDIENTE".equalsIgnoreCase(r.get("estado"))).count();
            long apr = rows.stream().filter(r -> "APROBADO".equalsIgnoreCase(r.get("estado"))).count();
            long obs = rows.stream().filter(r -> "OBSERVADO".equalsIgnoreCase(r.get("estado"))).count();
            long rej = rows.stream().filter(r -> "RECHAZADO".equalsIgnoreCase(r.get("estado"))).count();

            if (valPendientes != null) valPendientes.setText(String.valueOf(pend));
            if (valAprobados != null) valAprobados.setText(String.valueOf(apr));
            if (valObservados != null) valObservados.setText(String.valueOf(obs));
            if (valRechazados != null) valRechazados.setText(String.valueOf(rej));

            updatePaginationInfo();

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
            case "PENDIENTE" -> "Pendiente";
            case "APROBADO" -> "Aprobado";
            case "OBSERVADO" -> "Observado";
            case "RECHAZADO" -> "Rechazado";
            default -> state;
        };
    }

    private String badgeStyleClass(String state) {
        return switch (state) {
            case "PENDIENTE" -> "badge-orange-soft";
            case "APROBADO" -> "badge-green-soft";
            case "OBSERVADO" -> "badge-blue-soft";
            default -> "badge-red-soft";
        };
    }
}
