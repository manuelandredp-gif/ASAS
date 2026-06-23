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

public final class RestriccionesView extends GenericAdminView {
    private ComboBox<String> filterEntidad;
    private ComboBox<String> filterEstado;
    private TextField hsCodeSearch;
    private TextField productSearch;
    private Button btnClearFilters;

    private Label lblNoAplicaVal, lblRevisionVal, lblRestringidoVal, lblTotalReglasVal;

    public RestriccionesView(AuthSession session) {
        super(ServiceRegistry.getRestriccionService(), session, "Restricciones y permisos",
              "VUCE y entidades competentes",
              "RESTRICTIONS", "entidad", "descripcion", "estado");
    }

    @Override
    protected void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));

        // 1. Header
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox headerBox = new VBox(4, h1, sub);

        // 2. Filters Bar
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(12);
        filterGrid.setVgap(6);
        filterGrid.setPadding(new Insets(10, 0, 10, 0));

        Label lblHs = Ui.label("HS Code", "field-label");
        hsCodeSearch = new TextField();
        hsCodeSearch.setPromptText("Buscar HS Code...");
        hsCodeSearch.setPrefWidth(160);

        Label lblProd = Ui.label("Producto", "field-label");
        productSearch = new TextField();
        productSearch.setPromptText("Buscar producto...");
        productSearch.setPrefWidth(160);

        Label lblEnt = Ui.label("Entidad", "field-label");
        filterEntidad = new ComboBox<>();
        filterEntidad.getItems().addAll("Todas las entidades", "DIGEMID", "DIGESA", "SENASA", "MTC", "INDECOPI");
        filterEntidad.getSelectionModel().selectFirst();
        filterEntidad.setPrefWidth(160);

        Label lblEst = Ui.label("Estado", "field-label");
        filterEstado = new ComboBox<>();
        filterEstado.getItems().addAll("Todos los estados", "Activo", "No aplica", "Restringido");
        filterEstado.getSelectionModel().selectFirst();
        filterEstado.setPrefWidth(160);

        btnClearFilters = Ui.button("Limpiar filtros", "toolbar-button");
        btnClearFilters.setOnAction(e -> clearFilters());

        filterGrid.add(lblHs, 0, 0);
        filterGrid.add(hsCodeSearch, 0, 1);
        filterGrid.add(lblProd, 1, 0);
        filterGrid.add(productSearch, 1, 1);
        filterGrid.add(lblEnt, 2, 0);
        filterGrid.add(filterEntidad, 2, 1);
        filterGrid.add(lblEst, 3, 0);
        filterGrid.add(filterEstado, 3, 1);
        filterGrid.add(btnClearFilters, 4, 1);

        // Apply filters on action/typing
        hsCodeSearch.textProperty().addListener((obs, o, v) -> applyFilters());
        productSearch.textProperty().addListener((obs, o, v) -> applyFilters());
        filterEntidad.setOnAction(e -> applyFilters());
        filterEstado.setOnAction(e -> applyFilters());

        // 3. Main Split Container
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Left Pane: Table and Pagination
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        setupTableColumns();
        table.setPrefHeight(350);
        table.setMinHeight(200);

        HBox tableFooter = buildTableFooter();

        leftBox.getChildren().addAll(table, tableFooter);

        // Right Pane: Sidebar
        VBox sidebar = buildSidebar();
        ScrollPane sidebarScroll = new ScrollPane(sidebar);
        sidebarScroll.setPrefWidth(280);
        sidebarScroll.setMinWidth(280);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        mainContainer.getChildren().addAll(leftBox, sidebarScroll);

        root.getChildren().addAll(headerBox, filterGrid, mainContainer);
        refresh();
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        table.getStyleClass().add("premium-admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Columna Checkbox
        TableColumn<Map<String, String>, Boolean> selectCol = new TableColumn<>("");
        selectCol.setPrefWidth(40);
        selectCol.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(false));
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(cb);
                }
            }
        });

        // Columna Entidad (Logo iniciales + Nombre completo)
        TableColumn<Map<String, String>, String> entidadCol = new TableColumn<>("Entidad");
        entidadCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("entidad", "")));
        entidadCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String sub = "Ministerio";
                    String color = "#3b82f6";
                    String initials = item.substring(0, Math.min(2, item.length())).toUpperCase();

                    if ("DIGEMID".equalsIgnoreCase(item)) { sub = "Ministerio de Salud"; color = "#2563eb"; }
                    else if ("DIGESA".equalsIgnoreCase(item)) { sub = "Ministerio de Salud"; color = "#059669"; }
                    else if ("SENASA".equalsIgnoreCase(item)) { sub = "Min. de Desarrollo Agrario"; color = "#10b981"; }
                    else if ("MTC".equalsIgnoreCase(item)) { sub = "Ministerio de Transportes"; color = "#f59e0b"; }
                    else if ("INDECOPI".equalsIgnoreCase(item)) { sub = "Instituto de la Competencia"; color = "#dc2626"; }

                    Label avLabel = new Label(initials);
                    avLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");
                    StackPane logo = new StackPane(avLabel);
                    logo.setPrefSize(28, 28);
                    logo.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 50;");

                    Label nameLbl = new Label(item);
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 12px;");
                    Label subLbl = new Label(sub);
                    subLbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");
                    VBox text = new VBox(1, nameLbl, subLbl);

                    HBox cell = new HBox(8, logo, text);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(cell);
                }
            }
        });
        entidadCol.setPrefWidth(160);

        // Columna HS Code
        TableColumn<Map<String, String>, String> hsCol = new TableColumn<>("HS Code");
        hsCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String code = row.getOrDefault("hscode", "");
            if (code.isEmpty()) {
                // Generate simulated HS Code if missing
                code = "3004." + String.format("%02d.%02d.00", Math.abs(row.getOrDefault("id", "").hashCode()) % 90 + 10, Math.abs(row.getOrDefault("id", "").hashCode()) % 80 + 10);
            }
            return new SimpleStringProperty(code);
        });
        hsCol.setPrefWidth(110);

        // Columna Descripción
        TableColumn<Map<String, String>, String> descCol = new TableColumn<>("Descripción");
        descCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("descripcion", "")));
        descCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 11.5px; -fx-wrap-text: true;");
                }
            }
        });
        descCol.setPrefWidth(220);

        // Columna Tipo (Badge)
        TableColumn<Map<String, String>, String> tipoCol = new TableColumn<>("Tipo");
        tipoCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String estadoVal = row.getOrDefault("estado", "ACTIVO");
            String tipo = "Revisión";
            if ("BLOQUEADO".equalsIgnoreCase(estadoVal) || "RESTRINGIDO".equalsIgnoreCase(estadoVal)) {
                tipo = "Restringido";
            }
            return new SimpleStringProperty(tipo);
        });
        tipoCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    if ("Restringido".equals(item)) {
                        badge.setStyle("-fx-background-color: #fef2f2; -fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-size: 11px;");
                    } else {
                        badge.setStyle("-fx-background-color: #eff6ff; -fx-text-fill: #2563eb; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-size: 11px;");
                    }
                    setGraphic(badge);
                }
            }
        });
        tipoCol.setPrefWidth(90);

        // Columna Estado (Píldora con Bullet)
        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "ACTIVO")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Circle bullet = new Circle(3);
                    String text = "Activo";
                    String color = "#16a34a";
                    String bg = "#f0fdf4";

                    if ("ACTIVO".equalsIgnoreCase(item)) {
                        text = "Activo"; color = "#16a34a"; bg = "#f0fdf4";
                    } else if ("INACTIVO".equalsIgnoreCase(item) || "DESACTIVADO".equalsIgnoreCase(item) || "NO_APLICA".equalsIgnoreCase(item)) {
                        text = "No aplica"; color = "#64748b"; bg = "#f8fafc";
                    } else {
                        text = "Activo"; color = "#16a34a"; bg = "#f0fdf4";
                    }

                    bullet.setFill(Color.web(color));
                    Label textLabel = new Label(text);
                    textLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + color + "; -fx-font-size: 11px;");

                    HBox pill = new HBox(5, bullet, textLabel);
                    pill.setAlignment(Pos.CENTER_LEFT);
                    pill.setPadding(new Insets(3, 8, 3, 8));
                    pill.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 12; -fx-border-color: " + color + "33; -fx-border-radius: 12;");
                    setGraphic(pill);
                }
            }
        });
        stateCol.setPrefWidth(100);

        // Columna Última Actualización
        TableColumn<Map<String, String>, String> accessCol = new TableColumn<>("Última actualización");
        accessCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String date = row.getOrDefault("actualizado", "19/05/2025 09:58");
            String user = row.getOrDefault("revisor", "María González");
            return new SimpleStringProperty(date + "\n" + user);
        });
        accessCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #475569; -fx-font-size: 11px;");
                }
            }
        });
        accessCol.setPrefWidth(140);

        // Columna Acciones (tres puntos ⋮)
        TableColumn<Map<String, String>, String> actCol = new TableColumn<>("");
        actCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Button menuBtn = new Button("⋮");
                    menuBtn.getStyleClass().add("action-icon-btn");
                    menuBtn.setStyle("-fx-font-size: 14px; -fx-text-fill: #94a3b8;");
                    menuBtn.setOnAction(e -> {
                        table.getSelectionModel().select(getIndex());
                        Map<String, String> sel = table.getSelectionModel().getSelectedItem();
                        Ui.info("Información de Regla", "Entidad: " + sel.get("entidad") + "\nDescripción: " + sel.get("descripcion") + "\nEstado: " + sel.get("estado"));
                    });
                    setGraphic(menuBtn);
                }
            }
        });
        actCol.setPrefWidth(40);

        table.getColumns().addAll(selectCol, entidadCol, hsCol, descCol, tipoCol, stateCol, accessCol, actCol);
    }

    private HBox buildTableFooter() {
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = Ui.label("Mostrando 1 a 10 de 56 resultados", "muted-text");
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
        Button btnPage6 = Ui.button("6", "toolbar-button");
        btnPage6.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnNext = Ui.button("»", "toolbar-button");
        paginator.getChildren().addAll(btnPrev, btnPage1, btnPage2, btnPage3, dots, btnPage6, btnNext);

        ComboBox<String> limit = new ComboBox<>();
        limit.getItems().addAll("10", "25", "50");
        limit.getSelectionModel().selectFirst();
        limit.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        Label limitLbl = new Label("Filas por página:");
        limitLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        HBox limitBox = new HBox(6, limitLbl, limit);
        limitBox.setAlignment(Pos.CENTER_LEFT);

        Label pageGoLbl = new Label("Ir a página:");
        pageGoLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        TextField pageInput = new TextField("1");
        pageInput.setPrefWidth(40);
        pageInput.setAlignment(Pos.CENTER);
        HBox pageGoBox = new HBox(6, pageGoLbl, pageInput);
        pageGoBox.setAlignment(Pos.CENTER_LEFT);

        footer.getChildren().addAll(limitBox, Ui.spacer(), paginator, Ui.spacer(), pageGoBox);
        return footer;
    }

    private VBox buildSidebar() {
        VBox card = new VBox(16);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(20));

        // Resumen de restricciones Title
        Label titleLabel = Ui.label("Resumen de restricciones", "section-title");
        titleLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");

        VBox statsBox = new VBox(10);
        statsBox.setPadding(new Insets(6, 0, 6, 0));

        lblNoAplicaVal = new Label("12");
        lblRevisionVal = new Label("36");
        lblRestringidoVal = new Label("8");
        lblTotalReglasVal = new Label("56");

        statsBox.getChildren().addAll(
            buildStatRow("⛔", "No aplica", "12 (21.4%)", lblNoAplicaVal),
            buildStatRow("📄", "Revisión", "36 (64.3%)", lblRevisionVal),
            buildStatRow("🔒", "Restringido", "8 (14.3%)", lblRestringidoVal)
        );

        // Total de reglas row
        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        totalRow.setPadding(new Insets(8, 0, 0, 0));
        Label totalTextLbl = new Label("Total de reglas");
        totalTextLbl.setStyle("-fx-font-weight: 700; -fx-font-size: 12.5px; -fx-text-fill: #1e293b;");
        lblTotalReglasVal.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");
        totalRow.getChildren().addAll(totalTextLbl, Ui.spacer(), lblTotalReglasVal);

        Separator sep1 = new Separator();

        // Acciones rápidas Title
        Label actionsLabel = Ui.label("Acciones rápidas", "section-title");
        actionsLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");

        Button btnNew = Ui.button("+ Nueva regla", "primary-toolbar-button");
        btnNew.setDisable(!session.can("RESTRICTIONS:CREATE"));
        btnNew.setMaxWidth(Double.MAX_VALUE);
        btnNew.setOnAction(e -> createDialog());

        Button btnEdit = Ui.button("Editar regla", "toolbar-button");
        btnEdit.setDisable(!session.can("RESTRICTIONS:UPDATE"));
        btnEdit.setMaxWidth(Double.MAX_VALUE);
        btnEdit.setOnAction(e -> editSelected());

        Button btnDisable = Ui.button("Desactivar regla", "toolbar-button");
        btnDisable.setStyle("-fx-text-fill: #dc2626; -fx-border-color: #fca5a5;");
        btnDisable.setDisable(!session.can("RESTRICTIONS:DISABLE"));
        btnDisable.setMaxWidth(Double.MAX_VALUE);
        btnDisable.setOnAction(e -> {
            Map<String, String> sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.warn(title, "Selecciona una regla."); return; }
            FxTasks.run(() -> {
                Map<String, Object> updates = new HashMap<>(sel);
                updates.put("estado", "INACTIVO");
                return service.update(idOf(sel), JsonUtil.json(updates));
            }, res -> {
                Ui.info(title, "Regla desactivada correctamente.");
                refresh();
            }, ex -> Ui.error(title, ex.getMessage()));
        });

        VBox actionsBox = new VBox(8, btnNew, btnEdit, btnDisable);

        Separator sep2 = new Separator();

        // Cumplimiento normativo Card
        VBox helpBox = new VBox(6,
            Ui.label("⚠️ Cumplimiento normativo", "brand-title"),
            new Label("Mantén actualizadas tus reglas para asegurar el cumplimiento de las normativas de VUCE."),
            new Hyperlink("Ver guía de cumplimiento →")
        );
        helpBox.setStyle("-fx-background-color: #fffbeb; -fx-padding: 12; -fx-background-radius: 8; -fx-border-color: #fde68a; -fx-border-width: 1;");
        helpBox.getChildren().get(0).setStyle("-fx-text-fill: #92400e; -fx-font-weight: bold; -fx-font-size: 12px;");
        helpBox.getChildren().get(1).setStyle("-fx-text-fill: #78350f; -fx-font-size: 11px;");
        ((Hyperlink) helpBox.getChildren().get(2)).setStyle("-fx-text-fill: #2563eb; -fx-font-size: 11px; -fx-font-weight: bold;");

        card.getChildren().addAll(titleLabel, statsBox, totalRow, sep1, actionsLabel, actionsBox, sep2, helpBox);
        return card;
    }

    private HBox buildStatRow(String icon, String label, String defaultVal, Label countRef) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 14px;");

        Label textLbl = new Label(label);
        textLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #475569;");

        countRef.setText(defaultVal);
        countRef.setStyle("-fx-font-weight: 700; -fx-font-size: 12.5px; -fx-text-fill: #1e293b;");

        row.getChildren().addAll(iconLbl, textLbl, Ui.spacer(), countRef);
        return row;
    }

    private void clearFilters() {
        hsCodeSearch.clear();
        productSearch.clear();
        filterEntidad.getSelectionModel().selectFirst();
        filterEstado.getSelectionModel().selectFirst();
        applyFilters();
    }

    private void applyFilters() {
        String hs = hsCodeSearch.getText() == null ? "" : hsCodeSearch.getText().trim().toLowerCase();
        String prod = productSearch.getText() == null ? "" : productSearch.getText().trim().toLowerCase();
        String ent = filterEntidad.getValue();
        String est = filterEstado.getValue();

        ObservableList<Map<String, String>> filtered = rows.stream().filter(r -> {
            boolean matchHs = hs.isEmpty() || r.getOrDefault("hscode", "").toLowerCase().contains(hs);
            boolean matchProd = prod.isEmpty() || r.getOrDefault("descripcion", "").toLowerCase().contains(prod);
            boolean matchEnt = "Todas las entidades".equals(ent) || ent.equalsIgnoreCase(r.get("entidad"));
            boolean matchEst = "Todos los estados".equals(est) || est.equalsIgnoreCase(prettyState(r.get("estado")));
            return matchHs && matchProd && matchEnt && matchEst;
        }).collect(Collectors.toCollection(FXCollections::observableArrayList));

        table.setItems(filtered);
    }

    private String prettyState(String st) {
        if ("ACTIVO".equalsIgnoreCase(st)) return "Activo";
        if ("INACTIVO".equalsIgnoreCase(st) || "DESACTIVADO".equalsIgnoreCase(st) || "NO_APLICA".equalsIgnoreCase(st)) return "No aplica";
        if ("RESTRINGIDO".equalsIgnoreCase(st) || "BLOQUEADO".equalsIgnoreCase(st)) return "Restringido";
        return st;
    }

    @Override
    protected void onDataLoaded() {
        javafx.application.Platform.runLater(() -> {
            applyFilters();
            long total = rows.size();
            long noAplica = rows.stream().filter(r -> "INACTIVO".equalsIgnoreCase(r.get("estado")) || "NO_APLICA".equalsIgnoreCase(r.get("estado"))).count();
            long restringido = rows.stream().filter(r -> "RESTRINGIDO".equalsIgnoreCase(r.get("estado")) || "BLOQUEADO".equalsIgnoreCase(r.get("estado"))).count();
            long revision = total - noAplica - restringido;

            if (lblNoAplicaVal != null) lblNoAplicaVal.setText(noAplica + " (" + String.format("%.1f", total > 0 ? (noAplica * 100.0 / total) : 0) + "%)");
            if (lblRevisionVal != null) lblRevisionVal.setText(revision + " (" + String.format("%.1f", total > 0 ? (revision * 100.0 / total) : 0) + "%)");
            if (lblRestringidoVal != null) lblRestringidoVal.setText(restringido + " (" + String.format("%.1f", total > 0 ? (restringido * 100.0 / total) : 0) + "%)");
            if (lblTotalReglasVal != null) lblTotalReglasVal.setText(String.valueOf(total));
        });
    }
}
