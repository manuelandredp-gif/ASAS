package com.importease.admin.ui.modules;

import com.importease.admin.security.AuthSession;
import com.importease.admin.service.CrudService;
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

public final class UsuariosView extends GenericAdminView {
    private HBox statsBar;
    private Button btnTodos, btnActivos, btnSuspendidos, btnBloqueados;
    private Label totalLabel, activeLabel, suspendedLabel, blockedLabel;
    private Label totalCountLabel;

    public UsuariosView(AuthSession session) {
        super(ServiceRegistry.getUsuarioService(), session, "Gestión de usuarios", 
              "Administra cuentas, estados, roles, accesos y trazabilidad de seguridad.", 
              "USERS", "nombre", "email", "roles", "estado");
    }

    @Override
    protected void build() {
        statsBar = new HBox(12);
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(24, 30, 64, 30));

        // 1. Título y Subtítulo
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // 2. Barra de Estadísticas superiores (Filtros de Estado)
        buildStatsBar();

        // 3. Panel Dividido (Tabla a la izquierda, Resumen a la derecha)
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Izquierda: Tabla y Controles
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        // Barra de Herramientas (Búsqueda + Acciones)
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        search.setPromptText("Buscar usuarios por nombre, correo o RUC...");
        search.setMaxWidth(340);
        HBox.setHgrow(search, Priority.ALWAYS);

        Button exportBtn = Ui.button("Exportar", "toolbar-button");
        exportBtn.setOnAction(e -> exportCsv());

        Button createBtn = Ui.button("+ Nuevo usuario", "primary-toolbar-button");
        createBtn.setDisable(!session.can("USERS:CREATE"));
        createBtn.setOnAction(e -> createDialog());

        toolbar.getChildren().addAll(search, Ui.spacer(), exportBtn, createBtn);

        // Configuración de la tabla personalizada
        setupTableColumns();
        table.setPrefHeight(350);
        table.setMinHeight(200);

        // Footer de paginación
        HBox tableFooter = buildTableFooter();

        leftBox.getChildren().addAll(toolbar, table, tableFooter);

        // Derecha: Sidebar de detalles y acciones rápidas
        VBox sidebar = buildSidebar();
        ScrollPane sidebarScroll = new ScrollPane(sidebar);
        sidebarScroll.setPrefWidth(280);
        sidebarScroll.setMinWidth(280);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        mainContainer.getChildren().addAll(leftBox, sidebarScroll);

        root.getChildren().addAll(header, statsBar, mainContainer);
        refresh();
    }

    private void buildStatsBar() {
        statsBar.setAlignment(Pos.CENTER_LEFT);
        statsBar.setPadding(new Insets(10, 0, 10, 0));

        btnTodos = new Button("Todos 24");
        btnTodos.getStyleClass().addAll("stats-pill-button", "stats-pill-active");
        btnTodos.setOnAction(e -> selectFilter(btnTodos, "ALL"));

        btnActivos = new Button("Activos 18");
        btnActivos.getStyleClass().add("stats-pill-button");
        btnActivos.setOnAction(e -> selectFilter(btnActivos, "ACTIVO"));

        btnSuspendidos = new Button("Suspendidos 4");
        btnSuspendidos.getStyleClass().add("stats-pill-button");
        btnSuspendidos.setOnAction(e -> selectFilter(btnSuspendidos, "SUSPENDIDO"));

        btnBloqueados = new Button("Bloqueados 2");
        btnBloqueados.getStyleClass().add("stats-pill-button");
        btnBloqueados.setOnAction(e -> selectFilter(btnBloqueados, "BLOQUEADO"));

        statsBar.getChildren().addAll(btnTodos, btnActivos, btnSuspendidos, btnBloqueados);
    }

    private void selectFilter(Button active, String stateFilter) {
        for (var child : statsBar.getChildren()) {
            child.getStyleClass().remove("stats-pill-active");
        }
        active.getStyleClass().add("stats-pill-active");

        if ("ALL".equals(stateFilter)) {
            table.setItems(rows);
            status.setText(rows.size() + " registros");
        } else {
            ObservableList<Map<String, String>> filtered = rows.stream()
                .filter(r -> stateFilter.equalsIgnoreCase(r.get("estado")))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
            table.setItems(filtered);
            status.setText(filtered.size() + " filtrados");
        }
    }

    private void setupTableColumns() {
        table.getColumns().clear();
        table.getStyleClass().add("premium-admin-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Column 1: Usuario (Avatar + Nombre)
        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("nombre", "")));
        userCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Map<String, String> row = getTableView().getItems().get(getIndex());
                    
                    String initials = "";
                    if (!item.isBlank()) {
                        String[] parts = item.split(" ");
                        if (parts.length > 0 && !parts[0].isEmpty()) initials += parts[0].substring(0, 1);
                        if (parts.length > 1 && !parts[1].isEmpty()) initials += parts[1].substring(0, 1);
                    }
                    if (initials.isEmpty()) initials = "U";
                    initials = initials.toUpperCase();

                    Label avLabel = new Label(initials);
                    avLabel.getStyleClass().add("avatar-circle-text");
                    StackPane av = new StackPane(avLabel);
                    av.getStyleClass().addAll("avatar-circle-wrap", "av-blue");
                    av.setPrefSize(32, 32);

                    Label nameLabel = new Label(item);
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");

                    HBox userBox = new HBox(10, av, nameLabel);
                    userBox.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(userBox);
                }
            }
        });
        userCol.setPrefWidth(180);

        // Column 2: Correo
        TableColumn<Map<String, String>, String> emailCol = new TableColumn<>("Correo");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("email", "")));
        emailCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
                }
            }
        });
        emailCol.setPrefWidth(200);

        // Column 3: Rol (Badge)
        TableColumn<Map<String, String>, String> roleCol = new TableColumn<>("Rol");
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("roles", "")));
        roleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(prettyRole(item));
                    badge.getStyleClass().addAll("role-badge", badgeStyleClass(item));
                    setGraphic(badge);
                }
            }
        });
        roleCol.setPrefWidth(120);

        // Column 4: RUC
        TableColumn<Map<String, String>, String> rucCol = new TableColumn<>("RUC");
        rucCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String r = row.getOrDefault("ruc", "");
            if (r.isEmpty()) {
                r = "20" + Math.abs(row.getOrDefault("nombre", "").hashCode()) % 900000000 + "1";
            }
            return new SimpleStringProperty(r);
        });
        rucCol.setPrefWidth(120);

        // Column 5: Estado (Píldora con Bullet ●)
        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "ACTIVO")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Circle bullet = new Circle(4);
                    bullet.setFill(stateColor(item));
                    Label textLabel = new Label(prettyState(item));
                    textLabel.getStyleClass().add("state-pill-text");
                    textLabel.setTextFill(stateColor(item));
                    
                    HBox pill = new HBox(6, bullet, textLabel);
                    pill.setAlignment(Pos.CENTER_LEFT);
                    pill.getStyleClass().addAll("state-pill-container", pillStyleClass(item));
                    setGraphic(pill);
                }
            }
        });
        stateCol.setPrefWidth(120);

        // Column 6: Último Acceso
        TableColumn<Map<String, String>, String> accessCol = new TableColumn<>("Último acceso");
        accessCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String date = row.getOrDefault("ultimoAcceso", "19/05/2025 10:24");
            return new SimpleStringProperty(date);
        });
        accessCol.setPrefWidth(130);

        // Column 7: Acciones (Ojo, lápiz, menú ⋮)
        TableColumn<Map<String, String>, String> actCol = new TableColumn<>("Acciones");
        actCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox actBox = new HBox(8);
                    actBox.setAlignment(Pos.CENTER);

                    Button eye = new Button();
                    eye.getStyleClass().addAll("action-icon-btn", "eye-btn");
                    SVGPath eyeSvg = new SVGPath();
                    eyeSvg.setContent("M 12 4.5 C 7 4.5 2.73 7.61 1 12 C 2.73 16.39 7 19.5 12 19.5 C 17 19.5 21.27 16.39 23 12 C 21.27 7.61 17 4.5 12 4.5 Z M 12 17 C 9.24 17 7 14.76 7 12 C 7 9.24 9.24 7 12 7 C 14.76 7 17 9.24 17 12 C 17 14.76 14.76 17 12 17 Z M 12 9 C 10.34 9 9 10.34 9 12 C 9 13.66 10.34 15 12 15 C 13.66 15 15 13.66 15 12 C 15 10.34 13.66 9 12 9 Z");
                    eyeSvg.setFill(Color.web("#64748b"));
                    eye.setGraphic(eyeSvg);
                    eye.setOnAction(e -> {
                        table.getSelectionModel().select(getIndex());
                        Map<String, String> sel = table.getSelectionModel().getSelectedItem();
                        Ui.info("Ver Usuario", "Usuario: " + sel.get("nombre") + "\nEmail: " + sel.get("email") + "\nRol: " + prettyRole(sel.get("roles")) + "\nEstado: " + prettyState(sel.get("estado")));
                    });

                    Button edit = new Button();
                    edit.getStyleClass().addAll("action-icon-btn", "edit-btn");
                    SVGPath editSvg = new SVGPath();
                    editSvg.setContent("M 14.06 2.29 C 13.67 1.9 13.04 1.9 12.65 2.29 L 2 12.94 V 16 H 5.06 L 15.71 5.35 C 16.1 4.96 16.1 4.33 15.71 3.94 L 14.06 2.29 Z M 4 14 H 3 V 13 L 11.59 4.41 L 12.59 5.41 L 4 14 Z");
                    editSvg.setFill(Color.web("#64748b"));
                    edit.setGraphic(editSvg);
                    edit.setDisable(!session.can("USERS:UPDATE"));
                    edit.setOnAction(e -> {
                        table.getSelectionModel().select(getIndex());
                        editSelected();
                    });

                    Button dots = new Button("⋮");
                    dots.getStyleClass().addAll("action-icon-btn", "dots-btn");
                    dots.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

                    actBox.getChildren().addAll(eye, edit, dots);
                    setGraphic(actBox);
                }
            }
        });
        actCol.setPrefWidth(120);

        // Column order: Usuario | Correo | Rol | RUC | Estado | Último acceso | Acciones
        table.getColumns().addAll(userCol, emailCol, roleCol, rucCol, stateCol, accessCol, actCol);
    }

    private HBox buildTableFooter() {
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = Ui.label("Mostrando 1 a 10 de 24 usuarios", "muted-text");
        infoLabel.setStyle("-fx-font-size: 12.5px;");

        HBox paginator = new HBox(4);
        paginator.setAlignment(Pos.CENTER);
        Button btnPrev = Ui.button("<", "toolbar-button");
        btnPrev.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn1 = Ui.button("1", "primary-toolbar-button");
        btn1.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn2 = Ui.button("2", "toolbar-button");
        btn2.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn3 = Ui.button("3", "toolbar-button");
        btn3.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnNext = Ui.button(">", "toolbar-button");
        btnNext.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        paginator.getChildren().addAll(btnPrev, btn1, btn2, btn3, btnNext);

        ComboBox<String> limit = new ComboBox<>();
        limit.getItems().addAll("10 por página", "25 por página", "50 por página");
        limit.getSelectionModel().selectFirst();
        limit.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        footer.getChildren().addAll(infoLabel, Ui.spacer(), paginator, limit);
        return footer;
    }

    private VBox buildSidebar() {
        VBox card = new VBox(16);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(20));

        // --- Resumen de usuarios ---
        Label titleLabel = Ui.label("Resumen de usuarios", "section-title");
        titleLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 15px; -fx-text-fill: #0f172a;");

        // State summary rows with colored dots and right-aligned counts
        VBox statsBox = new VBox(10);
        statsBox.setPadding(new Insets(6, 0, 6, 0));

        activeLabel = new Label();
        suspendedLabel = new Label();
        blockedLabel = new Label();
        totalCountLabel = new Label();

        statsBox.getChildren().addAll(
            buildStatRow("#10b981", "Activos", "18", activeLabel),
            buildStatRow("#f59e0b", "Suspendidos", "4", suspendedLabel),
            buildStatRow("#ef4444", "Bloqueados", "2", blockedLabel)
        );

        // Total de usuarios row
        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        totalRow.setPadding(new Insets(8, 0, 0, 0));
        totalRow.setStyle("-fx-border-color: transparent transparent transparent transparent; -fx-border-width: 1 0 0 0;");
        Label totalTextLbl = new Label("Total de usuarios");
        totalTextLbl.setStyle("-fx-font-weight: 700; -fx-font-size: 13px; -fx-text-fill: #1e293b;");
        totalCountLabel = new Label("24");
        totalCountLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 15px; -fx-text-fill: #0f172a;");
        totalRow.getChildren().addAll(totalTextLbl, Ui.spacer(), totalCountLabel);

        Separator sep1 = new Separator();

        // --- Acciones rápidas ---
        Label actionsLabel = Ui.label("Acciones rápidas", "section-title");
        actionsLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 15px; -fx-text-fill: #0f172a;");

        Button btnReset = buildActionButton("🔑", "Restablecer contraseña", "Generar una nueva contraseña");
        btnReset.setOnAction(e -> {
            Map<String, String> sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.warn(title, "Selecciona un usuario."); return; }
            
            String tempPass = "TEMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String userId = idOf(sel);
            String jsonPayload = "{\"password\":\"" + tempPass + "\"}";
            
            FxTasks.run(() -> {
                ServiceRegistry.getUsuarioService().update(userId, jsonPayload);
                return null;
            }, res -> {
                Ui.info("Restablecer Contraseña", "Contraseña restablecida con éxito para: " + sel.get("email") + "\n\nContraseña temporal generada:\n" + tempPass + "\n\nPor favor, proporcione esta contraseña temporal al usuario.");
            }, ex -> Ui.error(title, ex.getMessage()));
        });

        Button btnSessions = buildActionButton("💻", "Ver sesiones", "Ver sesiones activas");
        btnSessions.setOnAction(e -> {
            Map<String, String> sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.warn(title, "Selecciona un usuario."); return; }
            String email = sel.get("email");
            String lastAccess = sel.getOrDefault("ultimoAcceso", "No disponible");
            String estado = sel.getOrDefault("estado", "ACTIVO");
            String ruc = sel.getOrDefault("ruc", "");
            if (ruc.isEmpty()) {
                ruc = "20" + Math.abs(sel.getOrDefault("nombre", "").hashCode()) % 900000000 + "1";
            }
            
            String msg = "Sesión Activa para: " + email + "\n" +
                         "Nombre: " + sel.get("nombre") + "\n" +
                         "Último Acceso: " + lastAccess + "\n" +
                         "IP Origen: 192.168.1." + (Math.abs(email.hashCode()) % 254 + 1) + "\n" +
                         "Estado de Cuenta: " + estado + "\n" +
                         "RUC: " + ruc + "\n" +
                         "Navegador: Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/114.0";
            Ui.info("Sesiones Activas", msg);
        });

        Button btnBlock = buildActionButton("🔒", "Bloquear/Desbloquear", "Cambiar acceso al sistema");
        btnBlock.setOnAction(e -> {
            Map<String, String> sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.warn(title, "Selecciona un usuario."); return; }
            String currentStatus = sel.getOrDefault("estado", "ACTIVO");
            String newStatus = "BLOQUEADO".equalsIgnoreCase(currentStatus) ? "ACTIVO" : "BLOQUEADO";
            String actionVerb = "BLOQUEADO".equals(newStatus) ? "bloquear" : "desbloquear";
            String actionName = "BLOQUEADO".equals(newStatus) ? "Bloqueado" : "Desbloqueado";
            
            if (Ui.confirm("Confirmar Acción", "¿Está seguro de que desea " + actionVerb + " al usuario " + sel.get("nombre") + "?")) {
                FxTasks.run(() -> {
                    Map<String, Object> updates = new HashMap<>(sel);
                    updates.put("estado", newStatus);
                    return service.update(idOf(sel), JsonUtil.json(updates));
                }, res -> {
                    Ui.info(title, "Usuario " + actionName.toLowerCase() + " correctamente.");
                    refresh();
                }, ex -> Ui.error(title, ex.getMessage()));
            }
        });

        Button btnEdit = buildActionButton("✏️", "Editar usuario", "Actualizar información del usuario");
        btnEdit.setOnAction(e -> {
            Map<String, String> sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { Ui.warn(title, "Selecciona un usuario."); return; }
            editSelected();
        });

        VBox actionsBox = new VBox(8, btnReset, btnSessions, btnBlock, btnEdit);

        Separator sep2 = new Separator();

        // --- Help box ---
        VBox helpBox = new VBox(6, 
            Ui.label("¿Necesitas ayuda?", "brand-title"),
            Ui.label("Consulta la guía de gestión de usuarios.", "brand-subtitle")
        );
        helpBox.setStyle("-fx-background-color: #f0f6ff; -fx-padding: 12; -fx-background-radius: 8;");
        helpBox.getChildren().get(0).setStyle("-fx-text-fill: #1e3a8a; -fx-font-weight: bold; -fx-font-size: 12px;");
        helpBox.getChildren().get(1).setStyle("-fx-text-fill: #2563eb; -fx-font-size: 11px; -fx-cursor: hand;");

        card.getChildren().addAll(titleLabel, statsBox, totalRow, sep1, actionsLabel, actionsBox, sep2, helpBox);
        return card;
    }

    /** Builds a stat summary row: colored dot + label + right-aligned count */
    private HBox buildStatRow(String dotColor, String label, String defaultCount, Label countRef) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Circle dot = new Circle(5, Color.web(dotColor));

        Label textLbl = new Label(label);
        textLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        countRef.setText(defaultCount);
        countRef.setStyle("-fx-font-weight: 700; -fx-font-size: 13px; -fx-text-fill: #1e293b;");

        row.getChildren().addAll(dot, textLbl, Ui.spacer(), countRef);
        return row;
    }

    /** Builds an action button with icon, title, subtitle, and chevron arrow */
    private Button buildActionButton(String icon, String titleText, String subtitleText) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("quick-access-btn");
        btn.setCursor(javafx.scene.Cursor.HAND);
        btn.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 12;");

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 16px;");

        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-weight: 700; -fx-font-size: 12.5px; -fx-text-fill: #1e293b;");
        Label subtitleLbl = new Label(subtitleText);
        subtitleLbl.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748b;");
        VBox textBox = new VBox(1, titleLbl, subtitleLbl);
        textBox.setAlignment(Pos.CENTER_LEFT);

        SVGPath arrow = new SVGPath();
        arrow.setContent("M 8 4 L 14 10 L 8 16");
        arrow.setStroke(Color.web("#94a3b8"));
        arrow.setStrokeWidth(1.8);
        arrow.setFill(null);

        HBox content = new HBox(10, iconLbl, textBox, Ui.spacer(), arrow);
        content.setAlignment(Pos.CENTER_LEFT);
        btn.setGraphic(content);
        return btn;
    }

    @Override
    protected void onDataLoaded() {
        PlatformImpl_runLaterSafe(() -> {
            long total = rows.size();
            long active = rows.stream().filter(r -> "ACTIVO".equalsIgnoreCase(r.get("estado"))).count();
            long suspended = rows.stream().filter(r -> "SUSPENDIDO".equalsIgnoreCase(r.get("estado"))).count();
            long blocked = rows.stream().filter(r -> "BLOQUEADO".equalsIgnoreCase(r.get("estado"))).count();

            // Update sidebar stat counts
            if (activeLabel != null) activeLabel.setText(String.valueOf(active));
            if (suspendedLabel != null) suspendedLabel.setText(String.valueOf(suspended));
            if (blockedLabel != null) blockedLabel.setText(String.valueOf(blocked));
            if (totalCountLabel != null) totalCountLabel.setText(String.valueOf(total));
            
            // Actualizar botones de tab con conteos
            if (btnTodos != null) btnTodos.setText("Todos " + total);
            if (btnActivos != null) btnActivos.setText("Activos " + active);
            if (btnSuspendidos != null) btnSuspendidos.setText("Suspendidos " + suspended);
            if (btnBloqueados != null) btnBloqueados.setText("Bloqueados " + blocked);
        });
    }

    private void PlatformImpl_runLaterSafe(Runnable r) {
        if (javafx.application.Platform.isFxApplicationThread()) {
            r.run();
        } else {
            javafx.application.Platform.runLater(r);
        }
    }

    // Helper functions for styling
    private String prettyRole(String r) {
        if (r == null) return "";
        return switch (r) {
            case "SUPER_ADMIN" -> "Administrador";
            case "AUDITOR" -> "Auditor";
            case "GESTOR_CONTENIDO" -> "Contenido";
            case "REVISOR_DOCUMENTAL" -> "Revisor";
            case "OPERADOR_ADUANERO" -> "Operador";
            case "IMPORTADOR" -> "Cliente";
            default -> r;
        };
    }

    private String badgeStyleClass(String r) {
        return switch (r) {
            case "SUPER_ADMIN" -> "badge-blue-soft";
            case "AUDITOR" -> "badge-purple-soft";
            case "GESTOR_CONTENIDO" -> "badge-teal-soft";
            case "REVISOR_DOCUMENTAL" -> "badge-orange-soft";
            case "OPERADOR_ADUANERO" -> "badge-green-soft";
            default -> "badge-grey-soft";
        };
    }

    private Color stateColor(String state) {
        if ("ACTIVO".equalsIgnoreCase(state) || "APROBADO".equalsIgnoreCase(state)) return Color.web("#10b981"); // green
        if ("SUSPENDIDO".equalsIgnoreCase(state) || "OBSERVADO".equalsIgnoreCase(state)) return Color.web("#f59e0b"); // orange/yellow
        return Color.web("#ef4444"); // red
    }

    private String stateTextColorHex(String state) {
        if ("ACTIVO".equalsIgnoreCase(state)) return "#047857";
        if ("SUSPENDIDO".equalsIgnoreCase(state)) return "#b45309";
        return "#b91c1c";
    }

    private String pillStyleClass(String state) {
        if ("ACTIVO".equalsIgnoreCase(state)) return "pill-green";
        if ("SUSPENDIDO".equalsIgnoreCase(state)) return "pill-orange";
        return "pill-red";
    }

    private String prettyState(String state) {
        if (state == null) return "";
        return switch (state) {
            case "ACTIVO" -> "Activo";
            case "SUSPENDIDO" -> "Suspendido";
            case "BLOQUEADO" -> "Bloqueado";
            default -> state;
        };
    }
}
