package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.Ui;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.*;

public final class FuentesView extends GenericAdminView {
    
    private VBox rightPanel;
    private Label lblSelectedSource;
    
    private TextField txtNombre;
    private TextField txtEntidad;
    private TextField txtUrl;
    private TextField txtTipoFuente;
    private ComboBox<String> cbConfiabilidad;
    private ComboBox<String> cbEstado;
    
    private Button btnSave;
    private Button btnNew;
    private Button btnTestUrl;

    public FuentesView(AuthSession session) {
        super(ServiceRegistry.getFuenteService(), session, "Fuentes Oficiales",
              "Registra URLs y fuentes normativas verificables para el motor aduanero.",
              "RESTRICTIONS", "nombre", "entidad", "url", "tipoFuente", "confiabilidad", "estado");
    }

    @Override
    protected void build() {
        rightPanel = new VBox(12);
        lblSelectedSource = Ui.label("Seleccione una Fuente", "section-title");

        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));

        // Header
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox headerBox = new VBox(4, h1, sub);

        // Main Container
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Left Pane: Table
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        table.setItems(rows);
        table.getStyleClass().add("admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(350);
        table.setMinHeight(200);

        setupTableColumns();

        HBox topToolbar = new HBox(10);
        topToolbar.setAlignment(Pos.CENTER_LEFT);
        btnNew = Ui.button("+ Nueva Fuente", "primary-toolbar-button");
        btnNew.setDisable(!session.can("SOURCES:CREATE"));
        btnNew.setOnAction(e -> clearFormForNew());
        
        search.setMaxWidth(220);
        search.textProperty().addListener((obs, old, val) -> applyFilter(val));
        
        topToolbar.getChildren().addAll(search, btnNew, Ui.spacer());
        leftBox.getChildren().addAll(topToolbar, table);

        // Right Pane: Editor Form
        rightPanel.getStyleClass().add("metric-card");
        rightPanel.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 12; -fx-border-color: #e2e8f0; -fx-border-width: 1;");
        rightPanel.setPrefWidth(380);
        rightPanel.setMinWidth(380);

        txtNombre = Ui.input("Nombre de la fuente (e.g. SUNAT)...");
        txtEntidad = Ui.input("Entidad vinculada...");
        txtUrl = Ui.input("Dirección URL completa...");
        txtTipoFuente = Ui.input("Tipo (e.g. Portal Web, Ley)...");
        
        cbConfiabilidad = new ComboBox<>();
        cbConfiabilidad.getItems().addAll("Alta", "Media", "Baja");
        cbConfiabilidad.getSelectionModel().selectFirst();
        cbConfiabilidad.getStyleClass().add("field-input");
        cbConfiabilidad.setPrefWidth(Double.MAX_VALUE);
        
        cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("ACTIVO", "INACTIVO");
        cbEstado.getSelectionModel().selectFirst();
        cbEstado.getStyleClass().add("field-input");
        cbEstado.setPrefWidth(Double.MAX_VALUE);

        btnSave = Ui.button("Guardar Cambios", "primary-toolbar-button");
        btnSave.setDisable(!session.can("SOURCES:UPDATE"));
        btnSave.setOnAction(e -> saveSource());

        btnTestUrl = Ui.button("Validar Conexión URL", "toolbar-button");
        btnTestUrl.setMaxWidth(Double.MAX_VALUE);
        btnTestUrl.setOnAction(e -> testUrlConnectivity());

        VBox formBox = new VBox(8);
        formBox.getChildren().addAll(
            Ui.label("Nombre de la Fuente", "field-label"), txtNombre,
            Ui.label("Entidad Vinculada", "field-label"), txtEntidad,
            Ui.label("Dirección URL", "field-label"), txtUrl,
            Ui.label("Tipo de Fuente", "field-label"), txtTipoFuente,
            Ui.label("Nivel de Confiabilidad", "field-label"), cbConfiabilidad,
            Ui.label("Estado", "field-label"), cbEstado
        );

        ScrollPane scrollForm = new ScrollPane(formBox);
        scrollForm.setFitToWidth(true);
        scrollForm.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollForm, Priority.ALWAYS);

        rightPanel.getChildren().addAll(lblSelectedSource, new Separator(), scrollForm, new Separator(), btnTestUrl, btnSave);

        mainContainer.getChildren().addAll(leftBox, rightPanel);

        root.getChildren().addAll(headerBox, mainContainer);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, val) -> selectSource(val));

        refresh();
    }

    private void setupTableColumns() {
        table.getColumns().clear();

        TableColumn<Map<String, String>, String> colName = new TableColumn<>("Fuente");
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("nombre", "")));
        colName.setMinWidth(120);

        TableColumn<Map<String, String>, String> colEntity = new TableColumn<>("Entidad");
        colEntity.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("entidad", "")));
        colEntity.setMinWidth(100);

        TableColumn<Map<String, String>, String> colUrl = new TableColumn<>("URL");
        colUrl.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("url", "")));
        colUrl.setMinWidth(180);

        TableColumn<Map<String, String>, String> colState = new TableColumn<>("Estado");
        colState.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "")));
        colState.setMinWidth(90);
        colState.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label lbl = new Label(item);
                    if ("ACTIVO".equalsIgnoreCase(item) || "Activo".equalsIgnoreCase(item)) {
                        lbl.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-padding: 4 8; -fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");
                    } else {
                        lbl.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-padding: 4 8; -fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");
                    }
                    setGraphic(lbl);
                }
            }
        });

        table.getColumns().addAll(colName, colEntity, colUrl, colState);
    }

    private void selectSource(Map<String, String> source) {
        if (source == null) {
            lblSelectedSource.setText("Seleccione una Fuente");
            return;
        }

        String name = source.getOrDefault("nombre", "");
        lblSelectedSource.setText("Editar Fuente: " + name);
        
        txtNombre.setText(name);
        txtEntidad.setText(source.getOrDefault("entidad", ""));
        txtUrl.setText(source.getOrDefault("url", ""));
        txtTipoFuente.setText(source.getOrDefault("tipoFuente", "Portal Web"));
        cbConfiabilidad.getSelectionModel().select(source.getOrDefault("confiabilidad", "Alta"));
        cbEstado.getSelectionModel().select("ACTIVO".equalsIgnoreCase(source.get("estado")) ? 0 : 1);
    }

    private void clearFormForNew() {
        table.getSelectionModel().clearSelection();
        lblSelectedSource.setText("Nueva Fuente");
        
        txtNombre.setText("");
        txtEntidad.setText("");
        txtUrl.setText("");
        txtTipoFuente.setText("");
        cbConfiabilidad.getSelectionModel().selectFirst();
        cbEstado.getSelectionModel().selectFirst();
        txtNombre.requestFocus();
    }

    private void saveSource() {
        String name = txtNombre.getText().trim();
        String url = txtUrl.getText().trim();
        if (name.isEmpty() || url.isEmpty()) {
            Ui.warn(title, "El nombre de la fuente y la dirección URL son obligatorios.");
            return;
        }

        Map<String, Object> form = new LinkedHashMap<>();
        form.put("nombre", name);
        form.put("entidad", txtEntidad.getText());
        form.put("url", url);
        form.put("tipoFuente", txtTipoFuente.getText());
        form.put("confiabilidad", cbConfiabilidad.getSelectionModel().getSelectedItem());
        form.put("estado", cbEstado.getSelectionModel().getSelectedItem());

        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            // Create
            FxTasks.run(() -> service.create(JsonUtil.json(form)), res -> {
                Ui.info(title, "Fuente oficial creada con éxito.");
                refresh();
                clearFormForNew();
            }, ex -> Ui.error(title, ex.getMessage()));
        } else {
            // Update
            String id = idOf(selected);
            FxTasks.run(() -> service.update(id, JsonUtil.json(form)), res -> {
                Ui.info(title, "Fuente oficial actualizada con éxito.");
                refresh();
            }, ex -> Ui.error(title, ex.getMessage()));
        }
    }

    private void testUrlConnectivity() {
        String url = txtUrl.getText().trim();
        if (url.isEmpty()) {
            Ui.warn(title, "Ingrese una dirección URL para probar.");
            return;
        }
        
        boolean isValidFormat = url.startsWith("http://") || url.startsWith("https://");
        if (isValidFormat) {
            String domain = url.substring(url.indexOf("://") + 3);
            isValidFormat = domain.length() > 3 && domain.contains(".");
        }

        final boolean valid = isValidFormat;
        FxTasks.run(() -> {
            Thread.sleep(800); // Simulate connection format check
            return valid;
        }, isValid -> {
            if (isValid) {
                Ui.info(title, "El formato de la URL es válido.\nNota: La verificación de conectividad de red no está disponible en modo DEV.");
            } else {
                Ui.error(title, "La URL ingresada no es válida. Debe comenzar con http:// o https:// y contener un dominio válido.");
            }
        }, ex -> Ui.error(title, ex.getMessage()));
    }

    @Override
    protected void onDataLoaded() {
        if (!rows.isEmpty() && table.getSelectionModel().getSelectedItem() == null) {
            table.getSelectionModel().selectFirst();
        }
    }
}
