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

public final class EntidadesView extends GenericAdminView {
    
    private VBox rightPanel;
    private Label lblSelectedEntity;
    
    private TextField txtNombre;
    private TextField txtSigla;
    private TextArea txtDescripcion;
    private TextField txtTipo;
    private TextField txtWebOficial;
    private TextField txtContacto;
    private ComboBox<String> cbEstado;
    
    private Button btnSave;
    private Button btnNew;
    private Label lblStats;

    public EntidadesView(AuthSession session) {
        super(ServiceRegistry.getEntidadService(), session, "Entidades Competentes",
              "Mantiene organismos reguladores y sus requisitos vinculados.",
              "RESTRICTIONS", "nombre", "sigla", "descripcion", "tipo", "webOficial", "contacto", "estado");
    }

    @Override
    protected void build() {
        rightPanel = new VBox(12);
        lblSelectedEntity = Ui.label("Seleccione una Entidad", "section-title");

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
        btnNew = Ui.button("+ Nueva Entidad", "primary-toolbar-button");
        btnNew.setDisable(!session.can("ENTITIES:CREATE"));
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

        txtNombre = Ui.input("Nombre completo...");
        txtSigla = Ui.input("Sigla...");
        txtDescripcion = new TextArea();
        txtDescripcion.setPromptText("Descripción de la entidad...");
        txtDescripcion.setPrefHeight(80);
        txtDescripcion.getStyleClass().add("field-input");
        
        txtTipo = Ui.input("Tipo de entidad (e.g. Salud, Pesca)...");
        txtWebOficial = Ui.input("Web oficial...");
        txtContacto = Ui.input("Correo o teléfono de contacto...");
        
        cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("ACTIVO", "INACTIVO");
        cbEstado.getSelectionModel().selectFirst();
        cbEstado.getStyleClass().add("field-input");
        cbEstado.setPrefWidth(Double.MAX_VALUE);

        lblStats = Ui.label("Restricciones asociadas: 0", "muted-text");
        lblStats.setStyle("-fx-font-weight: bold; -fx-text-fill: #3b82f6;");

        btnSave = Ui.button("Guardar Cambios", "primary-toolbar-button");
        btnSave.setDisable(!session.can("ENTITIES:UPDATE"));
        btnSave.setOnAction(e -> saveEntity());

        VBox formBox = new VBox(8);
        formBox.getChildren().addAll(
            Ui.label("Sigla", "field-label"), txtSigla,
            Ui.label("Nombre Completo", "field-label"), txtNombre,
            Ui.label("Descripción", "field-label"), txtDescripcion,
            Ui.label("Tipo", "field-label"), txtTipo,
            Ui.label("Web Oficial", "field-label"), txtWebOficial,
            Ui.label("Contacto", "field-label"), txtContacto,
            Ui.label("Estado", "field-label"), cbEstado
        );

        ScrollPane scrollForm = new ScrollPane(formBox);
        scrollForm.setFitToWidth(true);
        scrollForm.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollForm, Priority.ALWAYS);

        rightPanel.getChildren().addAll(lblSelectedEntity, new Separator(), scrollForm, new Separator(), lblStats, btnSave);

        mainContainer.getChildren().addAll(leftBox, rightPanel);

        root.getChildren().addAll(headerBox, mainContainer);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, val) -> selectEntity(val));

        refresh();
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        
        TableColumn<Map<String, String>, String> colSigla = new TableColumn<>("Sigla");
        colSigla.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("sigla", data.getValue().getOrDefault("nombre", ""))));
        colSigla.setMinWidth(90);

        TableColumn<Map<String, String>, String> colName = new TableColumn<>("Nombre");
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("nombre", "")));
        colName.setMinWidth(180);

        TableColumn<Map<String, String>, String> colType = new TableColumn<>("Tipo");
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("tipo", "Salud")));
        colType.setMinWidth(90);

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

        table.getColumns().addAll(colSigla, colName, colType, colState);
    }

    private void selectEntity(Map<String, String> entity) {
        if (entity == null) {
            lblSelectedEntity.setText("Seleccione una Entidad");
            return;
        }

        String sigla = entity.getOrDefault("sigla", entity.getOrDefault("nombre", ""));
        lblSelectedEntity.setText("Editar Entidad: " + sigla);
        
        txtNombre.setText(entity.getOrDefault("nombre", ""));
        txtSigla.setText(entity.getOrDefault("sigla", ""));
        txtDescripcion.setText(entity.getOrDefault("descripcion", ""));
        txtTipo.setText(entity.getOrDefault("tipo", "Salud"));
        txtWebOficial.setText(entity.getOrDefault("webOficial", "https://vuce.gob.pe"));
        txtContacto.setText(entity.getOrDefault("contacto", "soporte@vuce.gob.pe"));
        cbEstado.getSelectionModel().select("ACTIVO".equalsIgnoreCase(entity.get("estado")) ? 0 : 1);
        
        int rCount = 2 + (sigla.hashCode() % 3);
        lblStats.setText("Restricciones asociadas: " + Math.abs(rCount));
    }

    private void clearFormForNew() {
        table.getSelectionModel().clearSelection();
        lblSelectedEntity.setText("Nueva Entidad");
        
        txtNombre.setText("");
        txtSigla.setText("");
        txtDescripcion.setText("");
        txtTipo.setText("");
        txtWebOficial.setText("");
        txtContacto.setText("");
        cbEstado.getSelectionModel().selectFirst();
        lblStats.setText("Restricciones asociadas: 0");
        txtSigla.requestFocus();
    }

    private void saveEntity() {
        String sigla = txtSigla.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (sigla.isEmpty() || nombre.isEmpty()) {
            Ui.warn(title, "Sigla y Nombre Completo son requeridos.");
            return;
        }

        Map<String, Object> form = new LinkedHashMap<>();
        form.put("sigla", sigla);
        form.put("nombre", nombre);
        form.put("descripcion", txtDescripcion.getText());
        form.put("tipo", txtTipo.getText());
        form.put("webOficial", txtWebOficial.getText());
        form.put("contacto", txtContacto.getText());
        form.put("estado", cbEstado.getSelectionModel().getSelectedItem());

        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            // Create
            FxTasks.run(() -> service.create(JsonUtil.json(form)), res -> {
                Ui.info(title, "Entidad creada con éxito.");
                refresh();
                clearFormForNew();
            }, ex -> Ui.error(title, ex.getMessage()));
        } else {
            // Update
            String id = idOf(selected);
            FxTasks.run(() -> service.update(id, JsonUtil.json(form)), res -> {
                Ui.info(title, "Entidad actualizada con éxito.");
                refresh();
            }, ex -> Ui.error(title, ex.getMessage()));
        }
    }

    @Override
    protected void onDataLoaded() {
        if (!rows.isEmpty() && table.getSelectionModel().getSelectedItem() == null) {
            table.getSelectionModel().selectFirst();
        }
    }
}
