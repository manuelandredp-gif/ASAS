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

import java.util.*;

public final class RolesPermisosView extends GenericAdminView {
    
    private VBox rightPanel;
    private ScrollPane scrollPermissions;
    private VBox permissionsContainer;
    private Label lblSelectedRole;
    private final List<CheckBox> checkBoxes = new ArrayList<>();
    private Button btnSavePerms;
    private Button btnResetPerms;
    private Button btnShowUsers;

    public RolesPermisosView(AuthSession session) {
        super(ServiceRegistry.getRolPermisoService(), session, "Roles y Permisos",
              "Controla privilegios administrativos por rol y acción.",
              "ROLES", "nombre", "descripcion", "estado");
    }

    @Override
    protected void build() {
        rightPanel = new VBox(12);
        scrollPermissions = new ScrollPane();
        permissionsContainer = new VBox(8);
        lblSelectedRole = Ui.label("Seleccione un Rol", "section-title");
        btnSavePerms = Ui.button("Guardar Permisos", "primary-toolbar-button");
        btnResetPerms = Ui.button("Restaurar por Defecto", "toolbar-button");
        btnShowUsers = Ui.button("Ver usuarios del rol", "toolbar-button");

        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 20, 24));

        // Header
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox headerBox = new VBox(4, h1, sub);

        // Main Container
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Left Pane: Roles Table
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        table.setItems(rows);
        table.getStyleClass().add("admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Setup columns
        setupTableColumns();

        leftBox.getChildren().addAll(table);

        // Right Pane: Permissions Editor
        rightPanel.getStyleClass().add("metric-card");
        rightPanel.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 12; -fx-border-color: #e2e8f0; -fx-border-width: 1;");
        rightPanel.setPrefWidth(380);
        rightPanel.setMinWidth(380);

        scrollPermissions.setContent(permissionsContainer);
        scrollPermissions.setFitToWidth(true);
        scrollPermissions.setPrefHeight(400);
        scrollPermissions.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPermissions, Priority.ALWAYS);

        btnSavePerms.setDisable(!session.can("ROLES:UPDATE"));
        btnSavePerms.setOnAction(e -> savePermissions());

        btnResetPerms.setDisable(!session.can("ROLES:UPDATE"));
        btnResetPerms.setOnAction(e -> resetDefaultPermissions());

        btnShowUsers.setOnAction(e -> showUsersOfRole());

        HBox btnBox = new HBox(8, btnSavePerms, btnResetPerms);
        btnBox.setAlignment(Pos.CENTER_LEFT);

        rightPanel.getChildren().addAll(lblSelectedRole, new Separator(), scrollPermissions, new Separator(), btnShowUsers, btnBox);

        mainContainer.getChildren().addAll(leftBox, rightPanel);

        root.getChildren().addAll(headerBox, mainContainer);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, val) -> selectRole(val));

        refresh();
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        
        TableColumn<Map<String, String>, String> colName = new TableColumn<>("Nombre del Rol");
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("nombre", "")));
        colName.setMinWidth(140);

        TableColumn<Map<String, String>, String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("descripcion", "")));
        colDesc.setMinWidth(240);

        TableColumn<Map<String, String>, String> colState = new TableColumn<>("Estado");
        colState.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "")));
        colState.setMinWidth(100);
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

        table.getColumns().addAll(colName, colDesc, colState);
    }

    private void selectRole(Map<String, String> role) {
        permissionsContainer.getChildren().clear();
        checkBoxes.clear();
        if (role == null) {
            lblSelectedRole.setText("Seleccione un Rol");
            return;
        }

        String roleName = role.get("nombre");
        lblSelectedRole.setText("Permisos de: " + roleName);

        // Group permissions by prefix
        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (String perm : allPermissions()) {
            String prefix = perm.split(":")[0];
            grouped.computeIfAbsent(prefix, k -> new ArrayList<>()).add(perm);
        }

        // Get permissions currently active for the role
        String rawPerms = role.getOrDefault("permisos", "");
        Set<String> activePerms = new HashSet<>(Arrays.asList(rawPerms.split(",")));

        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            Label groupTitle = Ui.label(entry.getKey(), "field-label");
            groupTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a; -fx-padding: 6 0 2 0;");
            permissionsContainer.getChildren().add(groupTitle);

            for (String perm : entry.getValue()) {
                CheckBox cb = new CheckBox(perm);
                cb.setSelected(activePerms.contains(perm));
                cb.getStyleClass().add("field-input");
                cb.setStyle("-fx-font-size: 12px;");
                if ("SUPER_ADMIN".equalsIgnoreCase(roleName)) {
                    cb.setDisable(true); // SUPER_ADMIN permissions cannot be changed
                }
                permissionsContainer.getChildren().add(cb);
                checkBoxes.add(cb);
            }
        }
    }

    private void savePermissions() {
        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.warn(title, "Seleccione un rol primero.");
            return;
        }
        String roleName = selected.get("nombre");
        if ("SUPER_ADMIN".equalsIgnoreCase(roleName)) {
            Ui.warn(title, "Los permisos del SUPER_ADMIN no se pueden modificar.");
            return;
        }

        List<String> enabled = new ArrayList<>();
        for (CheckBox cb : checkBoxes) {
            if (cb.isSelected()) {
                enabled.add(cb.getText());
            }
        }

        String newPerms = String.join(",", enabled);
        Map<String, Object> updates = new HashMap<>(selected);
        updates.put("permisos", newPerms);
        String json = JsonUtil.json(updates);

        FxTasks.run(() -> {
            ServiceRegistry.getRolPermisoService().update(selected.get("id"), json);
            return null;
        }, res -> {
            Ui.info(title, "Permisos guardados para el rol " + roleName + ".");
            // Update the active session permissions dynamically
            if (session.hasRole(roleName)) {
                session.updatePermissions(new HashSet<>(enabled));
            }
            refresh();
        }, ex -> Ui.error(title, ex.getMessage()));
    }

    private void resetDefaultPermissions() {
        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        // Restore to original/initial list of permissions
        List<String> defaultPerms;
        if ("ADMIN".equalsIgnoreCase(selected.get("nombre"))) {
            defaultPerms = List.of("USERS:VIEW","USERS:CREATE","USERS:UPDATE","USERS:BLOCK","ROLES:VIEW","EXPEDIENTS:VIEW","EXPEDIENTS:CHANGE_STATUS","EXPEDIENTS:ADD_OBSERVATION","EXPEDIENTS:DOWNLOAD_PDF","DOCUMENTS:VIEW","DOCUMENTS:APPROVE","DOCUMENTS:OBSERVE","DOCUMENTS:REJECT","DOCUMENTS:DOWNLOAD","RESTRICTIONS:VIEW","RESTRICTIONS:CREATE","RESTRICTIONS:UPDATE","RESTRICTIONS:DISABLE","ENTITIES:VIEW","ENTITIES:CREATE","ENTITIES:UPDATE","SOURCES:VIEW","SOURCES:CREATE","SOURCES:UPDATE","CATALOGS:VIEW","CATALOGS:CREATE","CATALOGS:UPDATE","CATALOGS:IMPORT","CATALOGS:EXPORT","CONTENT:VIEW","CONTENT:CREATE","CONTENT:UPDATE","CONTENT:PUBLISH","AUDIT:VIEW","REPORTS:VIEW","REPORTS:EXPORT","CONFIG:VIEW","DASHBOARD:VIEW");
        } else if ("OPERADOR_ADUANERO".equalsIgnoreCase(selected.get("nombre"))) {
            defaultPerms = List.of("DASHBOARD:VIEW","EXPEDIENTS:VIEW","EXPEDIENTS:CHANGE_STATUS","EXPEDIENTS:ADD_OBSERVATION","EXPEDIENTS:DOWNLOAD_PDF");
        } else {
            defaultPerms = List.of("DASHBOARD:VIEW");
        }
        
        String newPerms = String.join(",", defaultPerms);
        Map<String, Object> updates = new HashMap<>(selected);
        updates.put("permisos", newPerms);
        String json = JsonUtil.json(updates);
        
        FxTasks.run(() -> {
            ServiceRegistry.getRolPermisoService().update(selected.get("id"), json);
            return null;
        }, res -> {
            Ui.info(title, "Permisos restaurados a valores por defecto.");
            refresh();
        }, ex -> Ui.error(title, ex.getMessage()));
    }

    private void showUsersOfRole() {
        Map<String, String> selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        String roleName = selected.get("nombre");
        
        FxTasks.run(() -> ServiceRegistry.getUsuarioService().getAll(),
            usersJson -> {
                List<Map<String, String>> users = JsonUtil.objects(usersJson);
                StringBuilder sb = new StringBuilder();
                for (Map<String, String> u : users) {
                    String userRole = u.get("roles");
                    if (userRole != null && userRole.contains(roleName)) {
                        sb.append("- ").append(u.get("nombre")).append(" (").append(u.get("email")).append(")\n");
                    }
                }
                if (sb.length() == 0) {
                    sb.append("Ningún usuario tiene asignado este rol.");
                }
                Ui.info(title, "Usuarios asignados al rol " + roleName + ":\n" + sb.toString());
            },
            ex -> Ui.error(title, ex.getMessage())
        );
    }

    @Override
    protected void onDataLoaded() {
        javafx.application.Platform.runLater(() -> {
            if (table.getSelectionModel().getSelectedItem() == null && !rows.isEmpty()) {
                table.getSelectionModel().selectFirst();
            }
        });
    }

    private List<String> allPermissions() {
        return List.of(
            "DASHBOARD:VIEW",
            "USERS:VIEW", "USERS:CREATE", "USERS:UPDATE", "USERS:BLOCK", "USERS:RESET_PASSWORD", "USERS:ASSIGN_ROLES",
            "ROLES:VIEW", "ROLES:UPDATE",
            "EXPEDIENTS:VIEW", "EXPEDIENTS:CHANGE_STATUS", "EXPEDIENTS:ADD_OBSERVATION", "EXPEDIENTS:DOWNLOAD_PDF",
            "DOCUMENTS:VIEW", "DOCUMENTS:APPROVE", "DOCUMENTS:OBSERVE", "DOCUMENTS:REJECT", "DOCUMENTS:DOWNLOAD",
            "RESTRICTIONS:VIEW", "RESTRICTIONS:CREATE", "RESTRICTIONS:UPDATE", "RESTRICTIONS:DISABLE",
            "ENTITIES:VIEW", "ENTITIES:CREATE", "ENTITIES:UPDATE",
            "SOURCES:VIEW", "SOURCES:CREATE", "SOURCES:UPDATE",
            "CATALOGS:VIEW", "CATALOGS:CREATE", "CATALOGS:UPDATE", "CATALOGS:IMPORT", "CATALOGS:EXPORT",
            "CONTENT:VIEW", "CONTENT:CREATE", "CONTENT:UPDATE", "CONTENT:PUBLISH",
            "AUDIT:VIEW", "AUDIT:EXPORT",
            "REPORTS:VIEW", "REPORTS:EXPORT",
            "CONFIG:VIEW", "CONFIG:UPDATE"
        );
    }
}
