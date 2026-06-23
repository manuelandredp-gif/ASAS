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
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.util.*;
import java.util.stream.Collectors;

public final class CatalogosView extends GenericAdminView {
    private TextField txtPartidaFilter;
    private ComboBox<String> cbTlcFilter;
    private ComboBox<String> cbCapituloFilter;
    
    // Sidebar fields
    private VBox sidebar;
    private TabPane sidebarTabPane;
    private Label sidebarPartidaHeader;
    private TextField txtPartida;
    private TextArea txtDescripcion;
    private ComboBox<String> cbCapitulo;
    private TextField txtPartida4Digitos;
    private ComboBox<String> cbUnidad;
    private ComboBox<String> cbEstado;
    private TextArea txtNotasInternas;
    private Button btnSave;
    private Button btnCancel;
    
    public CatalogosView(AuthSession session) {
        super(ServiceRegistry.getCatalogoService(), session, "Catálogos arancelarios",
              "Base arancelaria, incoterms, tributos y parámetros de cálculo.",
              "CATALOGS", "codigoHs", "descripcion", "estado");
    }

    @Override
    protected void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));

        // 1. Title & Subtitle
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox headerBox = new VBox(4, h1, sub);

        // 2. Metrics Bar
        HBox metricsBar = buildMetricsBar();

        // 3. Action Row
        HBox actionRow = buildActionRow();

        // 4. Search and Filters Row
        HBox filterRow = buildFilterRow();

        // 5. Main Content Container
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Left Box: Table & Paginator
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        setupTableColumns();
        table.setPrefHeight(350);
        table.setMinHeight(200);

        HBox tableFooter = buildTableFooter();
        leftBox.getChildren().addAll(table, tableFooter);

        // Right Box: Sidebar (Editar partida)
        sidebar = buildSidebar();
        ScrollPane sidebarScroll = new ScrollPane(sidebar);
        sidebarScroll.setPrefWidth(300);
        sidebarScroll.setMinWidth(300);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        mainContainer.getChildren().addAll(leftBox, sidebarScroll);

        root.getChildren().addAll(headerBox, metricsBar, actionRow, filterRow, mainContainer);
        refresh();
    }

    private HBox buildMetricsBar() {
        HBox bar = new HBox(12);
        bar.setPadding(new Insets(10, 0, 10, 0));

        HBox card1 = buildMetricCard("📦", "Total partidas", "13,842", "- 0.0% vs. ayer", "metric-blue");
        HBox card2 = buildMetricCard("📅", "Actualizadas hoy", "178", "+ 12.4% vs. ayer", "metric-green");
        HBox card3 = buildMetricCard("🌐", "Con TLC", "4,921", "+ 8.1% vs. ayer", "metric-yellow");
        HBox card4 = buildMetricCard("⚠️", "Alertas", "32", "+ 18.8% vs. ayer", "metric-red");

        bar.getChildren().addAll(card1, card2, card3, card4);
        return bar;
    }

    private HBox buildMetricCard(String icon, String titleText, String val, String trend, String styleClass) {
        HBox card = new HBox(12);
        card.getStyleClass().addAll("metric-card", styleClass);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 22px;");
        StackPane iconWrap = new StackPane(iconLbl);
        iconWrap.setPrefSize(42, 42);
        iconWrap.getStyleClass().add("metric-icon-wrap");

        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        Label valLbl = new Label(val);
        valLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 18px; -fx-text-fill: #0f172a;");
        Label trendLbl = new Label(trend);
        trendLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: " + (trend.startsWith("-") ? "#64748b" : "#16a34a") + ";");

        VBox box = new VBox(2, titleLbl, valLbl, trendLbl);
        card.getChildren().addAll(iconWrap, box);
        return card;
    }

    private HBox buildActionRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(0, 0, 10, 0));

        Button btnSync = Ui.button("🔄 Sincronizar SUNAT", "primary-toolbar-button");
        btnSync.setOnAction(e -> {
            Ui.info("Sincronizar SUNAT", "La sincronización externa de SUNAT está disponible solo en modo PROD.\nEn modo DEV, se utilizan los catálogos almacenados localmente en memoria.");
        });

        Button btnNew = Ui.button("+ Nueva partida", "toolbar-button");
        btnNew.setDisable(!session.can("CATALOGS:CREATE"));
        btnNew.setOnAction(e -> createDialog());

        Button btnExport = Ui.button("Exportar ⬇", "toolbar-button");
        btnExport.setDisable(!session.can("CATALOGS:EXPORT"));
        btnExport.setOnAction(e -> exportCsv());

        Label lblLastSync = new Label(" Última sincronización: 19/05/2025 09:15");
        lblLastSync.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        Circle dot = new Circle(3, Color.web("#16a34a"));
        HBox syncIndicator = new HBox(5, dot, lblLastSync);
        syncIndicator.setAlignment(Pos.CENTER_LEFT);

        row.getChildren().addAll(btnSync, btnNew, btnExport, Ui.spacer(), syncIndicator);
        return row;
    }

    private HBox buildFilterRow() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(0, 0, 12, 0));

        txtPartidaFilter = new TextField();
        txtPartidaFilter.setPromptText("Buscar por partida o descripción...");
        txtPartidaFilter.setPrefWidth(280);
        txtPartidaFilter.textProperty().addListener((obs, o, v) -> applyFilters());

        cbTlcFilter = new ComboBox<>();
        cbTlcFilter.getItems().addAll("TLC: Todos", "Perú", "México", "Chile", "EFTA", "Corea", "Sin TLC");
        cbTlcFilter.getSelectionModel().selectFirst();
        cbTlcFilter.setOnAction(e -> applyFilters());

        cbCapituloFilter = new ComboBox<>();
        cbCapituloFilter.getItems().addAll("Capítulo: Todos", "84 - Reactores, calderas, ...", "85 - Máquinas eléctricas");
        cbCapituloFilter.getSelectionModel().selectFirst();
        cbCapituloFilter.setOnAction(e -> applyFilters());

        Button btnClean = Ui.button("Limpiar filtros", "toolbar-button");
        btnClean.setOnAction(e -> {
            txtPartidaFilter.clear();
            cbTlcFilter.getSelectionModel().selectFirst();
            cbCapituloFilter.getSelectionModel().selectFirst();
            applyFilters();
        });

        row.getChildren().addAll(txtPartidaFilter, cbTlcFilter, cbCapituloFilter, Ui.spacer(), btnClean);
        return row;
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        table.getStyleClass().add("premium-admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Checkbox Col
        TableColumn<Map<String, String>, Boolean> selectCol = new TableColumn<>("");
        selectCol.setPrefWidth(40);
        selectCol.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(false));
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(cb);
            }
        });

        // Partida Col
        TableColumn<Map<String, String>, String> partidaCol = new TableColumn<>("Partida");
        partidaCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String code = row.getOrDefault("codigoHs", row.getOrDefault("nombre", ""));
            if (!code.startsWith("8")) {
                code = "8471.30.00.00";
            }
            return new SimpleStringProperty(code);
        });
        partidaCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
                }
            }
        });
        partidaCol.setPrefWidth(120);

        // Descripción Col
        TableColumn<Map<String, String>, String> descCol = new TableColumn<>("Descripción");
        descCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("descripcion", "")));
        descCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(item);
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 11.5px; -fx-wrap-text: true;");
                }
            }
        });
        descCol.setPrefWidth(240);

        // IGV
        TableColumn<Map<String, String>, String> igvCol = new TableColumn<>("IGV");
        igvCol.setCellValueFactory(data -> new SimpleStringProperty("18%"));
        igvCol.setPrefWidth(60);

        // Ad Valorem
        TableColumn<Map<String, String>, String> advCol = new TableColumn<>("Ad Valorem");
        advCol.setCellValueFactory(data -> new SimpleStringProperty("5%"));
        advCol.setPrefWidth(85);

        // IPM
        TableColumn<Map<String, String>, String> ipmCol = new TableColumn<>("IPM");
        ipmCol.setCellValueFactory(data -> new SimpleStringProperty("0%"));
        ipmCol.setPrefWidth(60);

        // ISC
        TableColumn<Map<String, String>, String> iscCol = new TableColumn<>("ISC");
        iscCol.setCellValueFactory(data -> new SimpleStringProperty("—"));
        iscCol.setPrefWidth(60);

        // TLC (Badge)
        TableColumn<Map<String, String>, String> tlcCol = new TableColumn<>("TLC");
        tlcCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String code = row.getOrDefault("codigoHs", row.getOrDefault("nombre", ""));
            String country = "Sin TLC";
            if (code.contains("8517") || code.contains("85")) country = "México";
            else if (code.contains("FOB")) country = "Chile";
            else if (code.contains("Arancel")) country = "EFTA";
            else if (code.contains("8471")) country = "Perú";
            return new SimpleStringProperty(country);
        });
        tlcCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label badge = new Label(item);
                    if ("Sin TLC".equalsIgnoreCase(item)) {
                        badge.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-padding: 2 8; -fx-background-radius: 4; -fx-font-size: 11px;");
                    } else {
                        badge.setStyle("-fx-background-color: #f0fdf4; -fx-text-fill: #15803d; -fx-padding: 2 8; -fx-background-radius: 4; -fx-font-size: 11px; -fx-font-weight: bold;");
                    }
                    setGraphic(badge);
                }
            }
        });
        tlcCol.setPrefWidth(90);

        // Estado
        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "ACTIVO")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Circle bullet = new Circle(3, Color.web("#16a34a"));
                    Label text = new Label("Activo");
                    text.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 11px;");
                    HBox box = new HBox(5, bullet, text);
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                }
            }
        });
        stateCol.setPrefWidth(80);

        // Acciones
        TableColumn<Map<String, String>, String> actCol = new TableColumn<>("Acciones");
        actCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Button edit = new Button("✏");
                    edit.getStyleClass().add("action-icon-btn");
                    edit.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
                    edit.setOnAction(e -> {
                        table.getSelectionModel().select(getIndex());
                        loadSelectedToSidebar();
                    });

                    Button menu = new Button("⋮");
                    menu.getStyleClass().add("action-icon-btn");
                    menu.setStyle("-fx-font-size: 14px; -fx-text-fill: #94a3b8;");

                    HBox box = new HBox(8, edit, menu);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
        actCol.setPrefWidth(85);

        table.getColumns().addAll(selectCol, partidaCol, descCol, igvCol, advCol, ipmCol, iscCol, tlcCol, stateCol, actCol);
    }

    private HBox buildTableFooter() {
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = Ui.label("Mostrando 1 a 25 de 13,842 partidas", "muted-text");
        infoLabel.setStyle("-fx-font-size: 12px;");

        HBox paginator = new HBox(4);
        paginator.setAlignment(Pos.CENTER);
        Button btnPrev = Ui.button("«", "toolbar-button");
        Button btnPage1 = Ui.button("1", "primary-toolbar-button");
        btnPage1.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnPage2 = Ui.button("2", "toolbar-button");
        btnPage2.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnPage3 = Ui.button("3", "toolbar-button");
        btnPage3.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Label dots = new Label("...");
        dots.setPadding(new Insets(0, 4, 0, 4));
        Button btnPage554 = Ui.button("554", "toolbar-button");
        btnPage554.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnNext = Ui.button("»", "toolbar-button");
        paginator.getChildren().addAll(btnPrev, btnPage1, btnPage2, btnPage3, dots, btnPage554, btnNext);

        ComboBox<String> limit = new ComboBox<>();
        limit.getItems().addAll("25 por página", "50 por página", "100 por página");
        limit.getSelectionModel().selectFirst();
        limit.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        footer.getChildren().addAll(infoLabel, Ui.spacer(), paginator, Ui.spacer(), limit);
        return footer;
    }

    private VBox buildSidebar() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        // Header: Title + Close (X)
        HBox sideHeader = new HBox();
        sideHeader.setAlignment(Pos.CENTER_LEFT);
        VBox headerText = new VBox(2);
        Label titleLbl = new Label("Editar partida");
        titleLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");
        sidebarPartidaHeader = new Label("8471.30.00.00");
        sidebarPartidaHeader.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        headerText.getChildren().addAll(titleLbl, sidebarPartidaHeader);

        Button btnClose = new Button("✕");
        btnClose.getStyleClass().add("action-icon-btn");
        btnClose.setOnAction(e -> clearSidebar());

        sideHeader.getChildren().addAll(headerText, Ui.spacer(), btnClose);

        // TabPane: General, Aranceles, TLC, Notas
        sidebarTabPane = new TabPane();
        sidebarTabPane.getStyleClass().add("admin-tabs");
        sidebarTabPane.setPrefHeight(380);

        // Tab General Contents
        VBox tabGeneral = new VBox(10);
        tabGeneral.setPadding(new Insets(10, 0, 10, 0));

        txtPartida = new TextField();
        txtPartida.setPromptText("Código arancelario");
        
        txtDescripcion = new TextArea();
        txtDescripcion.setPromptText("Descripción arancelaria...");
        txtDescripcion.setPrefRowCount(4);
        txtDescripcion.setWrapText(true);

        cbCapitulo = new ComboBox<>();
        cbCapitulo.getItems().addAll("84 - Reactores, calderas, ...", "85 - Máquinas eléctricas");
        cbCapitulo.getSelectionModel().selectFirst();
        cbCapitulo.setMaxWidth(Double.MAX_VALUE);

        txtPartida4Digitos = new TextField("8471");

        cbUnidad = new ComboBox<>();
        cbUnidad.getItems().addAll("u - Unidad", "kg - Kilogramo", "t - Tonelada");
        cbUnidad.getSelectionModel().selectFirst();
        cbUnidad.setMaxWidth(Double.MAX_VALUE);

        cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("Activo", "Inactivo");
        cbEstado.getSelectionModel().selectFirst();
        cbEstado.setMaxWidth(Double.MAX_VALUE);

        tabGeneral.getChildren().addAll(
            new VBox(4, Ui.label("Partida arancelaria", "field-label"), txtPartida),
            new VBox(4, Ui.label("Descripción", "field-label"), txtDescripcion),
            new HBox(8, 
                new VBox(4, Ui.label("Capítulo", "field-label"), cbCapitulo), 
                new VBox(4, Ui.label("Partida 4 dig.", "field-label"), txtPartida4Digitos)
            ),
            new HBox(8, 
                new VBox(4, Ui.label("Unidad", "field-label"), cbUnidad),
                new VBox(4, Ui.label("Estado", "field-label"), cbEstado)
            )
        );

        Tab tab1 = new Tab("General", tabGeneral);
        tab1.setClosable(false);

        // Tab Notas Contents
        VBox tabNotas = new VBox(10);
        tabNotas.setPadding(new Insets(10, 0, 10, 0));
        txtNotasInternas = new TextArea("Uso interno. Información visible solo para usuarios del sistema.");
        txtNotasInternas.setWrapText(true);
        txtNotasInternas.setPrefRowCount(8);
        tabNotas.getChildren().addAll(Ui.label("Notas internas", "field-label"), txtNotasInternas);

        Tab tab4 = new Tab("Notas", tabNotas);
        tab4.setClosable(false);

        // Dummy aranceles and tlc tabs
        Tab tab2 = new Tab("Aranceles", new VBox(10, Ui.label("Aranceles Base", "field-label")));
        tab2.setClosable(false);
        Tab tab3 = new Tab("TLC", new VBox(10, Ui.label("Tratados de Comercio", "field-label")));
        tab3.setClosable(false);

        sidebarTabPane.getTabs().addAll(tab1, tab2, tab3, tab4);

        // Actions: Cancel / Save
        btnCancel = Ui.button("Cancelar", "toolbar-button");
        btnCancel.setOnAction(e -> clearSidebar());
        btnSave = Ui.button("Guardar cambios", "primary-toolbar-button");
        btnSave.setDisable(!session.can("CATALOGS:UPDATE"));
        btnSave.setOnAction(e -> saveSidebarChanges());

        HBox actionsRow = new HBox(8, btnCancel, btnSave);
        actionsRow.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(sideHeader, sidebarTabPane, actionsRow);
        return card;
    }

    private void loadSelectedToSidebar() {
        Map<String, String> sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        sidebarPartidaHeader.setText(sel.getOrDefault("codigoHs", "8471.30.00.00"));
        txtPartida.setText(sel.getOrDefault("codigoHs", ""));
        txtDescripcion.setText(sel.getOrDefault("descripcion", ""));
        
        // Extract 4 digit
        String code = sel.getOrDefault("codigoHs", "");
        if (code.length() >= 4) {
            txtPartida4Digitos.setText(code.substring(0, 4));
        } else {
            txtPartida4Digitos.setText("8471");
        }
        cbEstado.setValue("ACTIVO".equalsIgnoreCase(sel.getOrDefault("estado", "ACTIVO")) ? "Activo" : "Inactivo");
    }

    private void clearSidebar() {
        sidebarPartidaHeader.setText("Selecciona una partida");
        txtPartida.clear();
        txtDescripcion.clear();
        txtPartida4Digitos.setText("8471");
    }

    private void saveSidebarChanges() {
        Map<String, String> sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { Ui.warn(title, "Selecciona una partida para guardar."); return; }

        String newPartida = txtPartida.getText().trim();
        String newDesc = txtDescripcion.getText().trim();
        String statusVal = "Activo".equals(cbEstado.getValue()) ? "ACTIVO" : "INACTIVO";

        if (newPartida.isEmpty() || newDesc.isEmpty()) {
            Ui.warn(title, "Completa todos los campos obligatorios.");
            return;
        }

        FxTasks.run(() -> {
            Map<String, Object> updates = new HashMap<>(sel);
            updates.put("codigoHs", newPartida);
            updates.put("nombre", newPartida);
            updates.put("descripcion", newDesc);
            updates.put("estado", statusVal);
            return service.update(idOf(sel), JsonUtil.json(updates));
        }, res -> {
            Ui.info(title, "Partida actualizada con éxito.");
            refresh();
            clearSidebar();
        }, ex -> Ui.error(title, ex.getMessage()));
    }

    private void applyFilters() {
        String query = txtPartidaFilter.getText() == null ? "" : txtPartidaFilter.getText().trim().toLowerCase();
        String tlc = cbTlcFilter.getValue();
        String cap = cbCapituloFilter.getValue();

        ObservableList<Map<String, String>> filtered = rows.stream().filter(r -> {
            String name = r.getOrDefault("codigoHs", r.getOrDefault("nombre", "")).toLowerCase();
            String desc = r.getOrDefault("descripcion", "").toLowerCase();
            boolean matchQuery = query.isEmpty() || name.contains(query) || desc.contains(query);

            String tlcVal = "Sin TLC";
            if (name.contains("8517") || name.contains("85")) tlcVal = "México";
            else if (name.contains("FOB")) tlcVal = "Chile";
            else if (name.contains("Arancel")) tlcVal = "EFTA";
            else if (name.contains("8471")) tlcVal = "Perú";

            boolean matchTlc = "TLC: Todos".equals(tlc) || tlc.contains(tlcVal);
            
            boolean matchCap = "Capítulo: Todos".equals(cap) || 
                               (cap.contains("84") && name.startsWith("84")) ||
                               (cap.contains("85") && name.startsWith("85"));

            return matchQuery && matchTlc && matchCap;
        }).collect(Collectors.toCollection(FXCollections::observableArrayList));

        table.setItems(filtered);
    }

    @Override
    protected void onDataLoaded() {
        applyFilters();
    }
}
