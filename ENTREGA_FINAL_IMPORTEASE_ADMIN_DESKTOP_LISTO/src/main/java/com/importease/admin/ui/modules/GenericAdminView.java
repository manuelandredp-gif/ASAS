package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.CrudService;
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
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class GenericAdminView implements AdminModuleView {
    protected final CrudService service;
    protected final AuthSession session;
    protected final String title;
    protected final String subtitle;
    protected final String permissionPrefix;
    protected final VBox root = new VBox(18);
    protected final TableView<Map<String, String>> table = new TableView<>();
    protected final ObservableList<Map<String, String>> rows = FXCollections.observableArrayList();
    protected final TextField search = Ui.input("Buscar...");
    protected final Label status = Ui.label("Listo", "status-text");
    protected final String[] defaultFields;

    public GenericAdminView(CrudService service, AuthSession session, String title, String subtitle, String permissionPrefix, String... defaultFields) {
        this.service = service;
        this.session = session;
        this.title = title;
        this.subtitle = subtitle;
        this.permissionPrefix = permissionPrefix;
        this.defaultFields = defaultFields.length == 0 ? new String[]{"nombre", "descripcion", "estado"} : defaultFields;
        table.setItems(rows);
        build();
    }

    protected void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(24, 30, 64, 30)); // Generous bottom padding
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button refresh = Ui.button("↻ Refrescar", "toolbar-button");
        refresh.setOnAction(e -> refresh());
        Button create = Ui.button("+ Nuevo", "primary-toolbar-button");
        create.setDisable(!session.can(permissionPrefix + ":CREATE"));
        create.setOnAction(e -> createDialog());
        Button edit = Ui.button("Editar", "toolbar-button");
        edit.setDisable(!session.can(permissionPrefix + ":UPDATE"));
        edit.setOnAction(e -> editSelected());
        Button export = Ui.button("Exportar", "toolbar-button");
        export.setOnAction(e -> exportCsv());
        search.setMaxWidth(280);
        search.textProperty().addListener((obs, old, val) -> applyFilter(val));
        toolbar.getChildren().addAll(search, refresh, create, edit, export, Ui.spacer(), status);
        table.setItems(rows);
        table.getStyleClass().add("admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(350);
        table.setMinHeight(200);
        VBox card = Ui.card(toolbar, table);
        // Do not force Priority.ALWAYS here, let the table stay at its preferred height
        // to ensure bottom panels remain visible and page scrolling handles the rest.
        VBox.setVgrow(card, Priority.ALWAYS);
        root.getChildren().addAll(h1, sub, card);
        refresh();
    }

    @Override public String title() { return title; }
    @Override public Parent getRoot() { return root; }

    @Override public void refresh() {
        status.setText("Cargando...");
        FxTasks.run(() -> service.getAll(), res -> {
            loadRows(res);
            status.setText(rows.size() + " registros");
        }, ex -> { status.setText("Error"); Ui.error(title, ex.getMessage()); });
    }

    protected void loadRows(String json) {
        List<Map<String, String>> parsed = JsonUtil.objects(json);
        if (parsed.isEmpty()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("respuesta", json == null ? "Sin respuesta" : json);
            parsed.add(row);
        }
        rows.setAll(parsed);
        table.setItems(rows);
        if (table.getColumns().isEmpty()) {
            rebuildColumns(parsed);
        }
        onDataLoaded();
    }

    protected void onDataLoaded() {
        // Override in subclasses
    }

    private void rebuildColumns(List<Map<String, String>> parsed) {
        table.getColumns().clear();
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        for (Map<String, String> r : parsed) keys.addAll(r.keySet());
        if (keys.isEmpty()) keys.add("respuesta");
        int count = 0;
        for (String key : keys) {
            if (count++ > 8) break;
            TableColumn<Map<String, String>, String> col = new TableColumn<>(pretty(key));
            col.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault(key, "")));
            col.setMinWidth(120);
            table.getColumns().add(col);
        }
    }

    protected void createDialog() {
        Optional<String> json = formDialog("Nuevo registro", null);
        json.ifPresent(payload -> FxTasks.run(() -> service.create(payload), res -> {
            Ui.info(title, "Registro creado correctamente."); refresh();
        }, ex -> Ui.error(title, ex.getMessage())));
    }

    protected void editSelected() {
        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { Ui.warn(title, "Selecciona un registro."); return; }
        Optional<String> json = formDialog("Editar registro", selected);
        json.ifPresent(payload -> {
            String id = idOf(selected);
            if (id.isBlank()) { Ui.warn(title, "No se encontró ID del registro seleccionado."); return; }
            FxTasks.run(() -> service.update(id, payload), res -> {
                Ui.info(title, "Registro actualizado correctamente."); refresh();
            }, ex -> Ui.error(title, ex.getMessage()));
        });
    }

    protected Optional<String> formDialog(String dialogTitle, Map<String, String> selected) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle(dialogTitle + " - " + title);
        VBox content = new VBox(12);
        content.setPadding(new Insets(18));
        List<TextField> fields = new ArrayList<>();
        for (String f : defaultFields) {
            TextField input = Ui.input(pretty(f));
            input.setText(selected == null ? "" : selected.getOrDefault(f, ""));
            input.setUserData(f);
            fields.add(input);
            content.getChildren().add(new VBox(6, Ui.label(pretty(f), "field-label"), input));
        }
        ButtonType save = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);
        
        Button btnOk = (Button) dialog.getDialogPane().lookupButton(save);
        btnOk.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            for (TextField f : fields) {
                if (f.getText() == null || f.getText().trim().isEmpty()) {
                    Ui.warn(dialogTitle, "El campo '" + pretty((String)f.getUserData()) + "' es obligatorio.");
                    event.consume();
                    return;
                }
            }
        });

        dialog.setResultConverter(button -> {
            if (button != save) return null;
            Map<String, Object> values = new LinkedHashMap<>();
            for (TextField f : fields) values.put(String.valueOf(f.getUserData()), f.getText().trim());
            return JsonUtil.json(values);
        });
        return dialog.showAndWait();
    }

    protected void exportCsv() {
        File file = Ui.chooseSave(root.getScene() == null ? null : root.getScene().getWindow(), "Exportar CSV", title.toLowerCase().replace(' ', '-') + ".csv");
        if (file == null) return;
        try (FileOutputStream out = new FileOutputStream(file)) {
            StringBuilder csv = new StringBuilder();
            for (TableColumn<Map<String, String>, ?> c : table.getColumns()) csv.append(c.getText()).append(';');
            csv.append('\n');
            for (Map<String, String> row : rows) {
                for (TableColumn<Map<String, String>, ?> c : table.getColumns()) csv.append(row.getOrDefault(c.getText().toLowerCase(), "").replace(';', ',')).append(';');
                csv.append('\n');
            }
            out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
            Ui.info(title, "Archivo exportado correctamente.");
        } catch (Exception e) { Ui.error(title, e.getMessage()); }
    }

    protected void applyFilter(String text) {
        // En modo DEV el filtro se puede hacer localmente
        if (text == null || text.isBlank()) {
            refresh();
            return;
        }
        String term = text.toLowerCase().trim();
        ObservableList<Map<String, String>> filtered = FXCollections.observableArrayList();
        for (Map<String, String> row : rows) {
            boolean matches = false;
            for (String val : row.values()) {
                if (val != null && val.toLowerCase().contains(term)) {
                    matches = true;
                    break;
                }
            }
            if (matches) filtered.add(row);
        }
        table.setItems(filtered);
        status.setText(filtered.size() + " filtrados");
    }

    protected String idOf(Map<String, String> row) {
        for (String k : List.of("id", "ID", "codigo", "codigoHs", "idUsuario", "idOperacion")) {
            String v = row.get(k);
            if (v != null && !v.isBlank()) return v;
        }
        return "";
    }

    private String pretty(String key) {
        if (key == null || key.isBlank()) return "";
        return Character.toUpperCase(key.charAt(0)) + key.substring(1);
    }
}
