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

public final class AuditoriaView extends GenericAdminView {
    private TextField txtSearch;
    private ComboBox<String> cbModulo;
    private ComboBox<String> cbUsuario;
    private ComboBox<String> cbNivel;
    
    private Label lblEventosTotales, lblExitososPorc, lblAdvertenciasCount, lblFallosCount;
    private Label lblEventosCountHeader;

    public AuditoriaView(AuthSession session) {
        super(ServiceRegistry.getAuditoriaService(), session, "Auditoría",
              "Eventos administrativos, seguridad y trazabilidad completa.",
              "AUDIT", "fecha", "usuario", "accion");
    }

    @Override
    protected void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));

        // 1. Header
        Label h1 = Ui.label(title, "page-title");
        Label sub = Ui.label(subtitle, "page-subtitle");
        VBox headerBox = new VBox(4, h1, sub);

        // 2. Filters Grid
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(12);
        filterGrid.setVgap(6);
        filterGrid.setPadding(new Insets(10, 0, 10, 0));

        Label lblB = Ui.label("Buscar", "field-label");
        txtSearch = new TextField();
        txtSearch.setPromptText("Buscar eventos...");
        txtSearch.setPrefWidth(160);
        txtSearch.textProperty().addListener((obs, o, v) -> applyFilters());

        Label lblM = Ui.label("Módulo", "field-label");
        cbModulo = new ComboBox<>();
        cbModulo.getItems().addAll("Todos los módulos", "Importaciones", "Documentos", "Usuarios", "Restricciones", "Catálogos", "Configuración", "Reportes");
        cbModulo.getSelectionModel().selectFirst();
        cbModulo.setOnAction(e -> applyFilters());

        Label lblU = Ui.label("Usuario", "field-label");
        cbUsuario = new ComboBox<>();
        cbUsuario.getItems().addAll("Todos los usuarios", "admin@importease.com", "operador@importease.com", "auditor@importease.com", "contenido@importease.com");
        cbUsuario.getSelectionModel().selectFirst();
        cbUsuario.setOnAction(e -> applyFilters());

        Label lblF = Ui.label("Rango de fechas", "field-label");
        TextField txtFecha = new TextField("12/05/2025 → 19/05/2025");
        txtFecha.setPrefWidth(180);
        txtFecha.setDisable(true);

        Label lblN = Ui.label("Nivel", "field-label");
        cbNivel = new ComboBox<>();
        cbNivel.getItems().addAll("Todos los niveles", "Éxito", "Advertencia", "Fallido");
        cbNivel.getSelectionModel().selectFirst();
        cbNivel.setOnAction(e -> applyFilters());

        filterGrid.add(lblB, 0, 0);
        filterGrid.add(txtSearch, 0, 1);
        filterGrid.add(lblM, 1, 0);
        filterGrid.add(cbModulo, 1, 1);
        filterGrid.add(lblU, 2, 0);
        filterGrid.add(cbUsuario, 2, 1);
        filterGrid.add(lblF, 3, 0);
        filterGrid.add(txtFecha, 3, 1);
        filterGrid.add(lblN, 4, 0);
        filterGrid.add(cbNivel, 4, 1);

        // 3. Main split layout
        HBox mainContainer = new HBox(20);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Left Pane: Table
        VBox leftBox = new VBox(12);
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        HBox tableHeader = new HBox();
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        lblEventosCountHeader = new Label("Registro de auditoría  (1,248 eventos)");
        lblEventosCountHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e293b;");
        Button btnRefresh = Ui.button("🔄 Actualizar", "toolbar-button");
        btnRefresh.setOnAction(e -> refresh());
        tableHeader.getChildren().addAll(lblEventosCountHeader, Ui.spacer(), btnRefresh);

        setupTableColumns();
        table.setPrefHeight(350);
        table.setMinHeight(200);

        HBox tableFooter = buildTableFooter();
        leftBox.getChildren().addAll(tableHeader, table, tableFooter);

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

        // Fecha
        TableColumn<Map<String, String>, String> dateCol = new TableColumn<>("Fecha 🠟");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("fecha", "19/05/2025 10:24:15")));
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #64748b; -fx-font-size: 11.5px;");
                }
            }
        });
        dateCol.setPrefWidth(120);

        // Módulo
        TableColumn<Map<String, String>, String> moduleCol = new TableColumn<>("Módulo");
        moduleCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String act = row.getOrDefault("accion", "").toLowerCase();
            String mod = "Sistema";
            if (act.contains("expediente") || act.contains("importacion")) mod = "Importaciones";
            else if (act.contains("documento")) mod = "Documentos";
            else if (act.contains("usuario")) mod = "Usuarios";
            else if (act.contains("restriccion")) mod = "Restricciones";
            else if (act.contains("catalogo")) mod = "Catálogos";
            else if (act.contains("configuracion")) mod = "Configuración";
            return new SimpleStringProperty(mod);
        });
        moduleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    String icon = "⚙️";
                    if ("Importaciones".equals(item)) icon = "📦";
                    else if ("Documentos".equals(item)) icon = "📄";
                    else if ("Usuarios".equals(item)) icon = "👥";
                    else if ("Restricciones".equals(item)) icon = "🛡️";
                    else if ("Catálogos".equals(item)) icon = "📁";
                    
                    Label iconLbl = new Label(icon);
                    Label nameLbl = new Label(item);
                    nameLbl.setStyle("-fx-text-fill: #1e293b; -fx-font-weight: 600; -fx-font-size: 11.5px;");
                    HBox cell = new HBox(6, iconLbl, nameLbl);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(cell);
                }
            }
        });
        moduleCol.setPrefWidth(110);

        // Evento
        TableColumn<Map<String, String>, String> eventCol = new TableColumn<>("Evento");
        eventCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("accion", "")));
        eventCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(item);
                    setStyle("-fx-text-fill: #334155; -fx-font-size: 12px; -fx-wrap-text: true;");
                }
            }
        });
        eventCol.setPrefWidth(260);

        // Usuario
        TableColumn<Map<String, String>, String> userCol = new TableColumn<>("Usuario");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("usuario", "admin@importease.com")));
        userCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(item);
                    setStyle("-fx-text-fill: #475569; -fx-font-size: 11.5px;");
                }
            }
        });
        userCol.setPrefWidth(130);

        // IP
        TableColumn<Map<String, String>, String> ipCol = new TableColumn<>("IP");
        ipCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("ip", "127.0.0.1")));
        ipCol.setPrefWidth(90);

        // Resultado (Badge)
        TableColumn<Map<String, String>, String> resultCol = new TableColumn<>("Resultado");
        resultCol.setCellValueFactory(data -> {
            Map<String, String> row = data.getValue();
            String act = row.getOrDefault("accion", "").toLowerCase();
            String res = "Éxito";
            if (act.contains("fallado") || act.contains("bloqueado") || act.contains("falló")) {
                res = "Fallido";
            } else if (act.contains("eliminación") || act.contains("elimino")) {
                res = "Advertencia";
            }
            return new SimpleStringProperty(res);
        });
        resultCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label badge = new Label(item);
                    if ("Éxito".equals(item)) {
                        badge.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 11px;");
                    } else if ("Advertencia".equals(item)) {
                        badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 11px;");
                    } else {
                        badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 11px;");
                    }
                    setGraphic(badge);
                }
            }
        });
        resultCol.setPrefWidth(90);

        table.getColumns().addAll(dateCol, moduleCol, eventCol, userCol, ipCol, resultCol);
    }

    private HBox buildTableFooter() {
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = Ui.label("Mostrando 1 a 15 de 1,248 eventos", "muted-text");
        infoLabel.setStyle("-fx-font-size: 12px;");

        HBox paginator = new HBox(4);
        paginator.setAlignment(Pos.CENTER);
        Button btnPrev = Ui.button("<", "toolbar-button");
        Button btn1 = Ui.button("1", "primary-toolbar-button");
        btn1.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn2 = Ui.button("2", "toolbar-button");
        btn2.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn3 = Ui.button("3", "toolbar-button");
        btn3.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn4 = Ui.button("4", "toolbar-button");
        btn4.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btn5 = Ui.button("5", "toolbar-button");
        btn5.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Label dots = new Label("...");
        dots.setPadding(new Insets(0, 4, 0, 4));
        Button btn84 = Ui.button("84", "toolbar-button");
        btn84.setStyle("-fx-pref-width: 32px; -fx-pref-height: 32px;");
        Button btnNext = Ui.button(">", "toolbar-button");
        paginator.getChildren().addAll(btnPrev, btn1, btn2, btn3, btn4, btn5, dots, btn84, btnNext);

        ComboBox<String> limit = new ComboBox<>();
        limit.getItems().addAll("15 por página", "50 por página", "100 por página");
        limit.getSelectionModel().selectFirst();
        limit.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        footer.getChildren().addAll(infoLabel, Ui.spacer(), paginator, Ui.spacer(), limit);
        return footer;
    }

    private VBox buildSidebar() {
        VBox card = new VBox(14);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        // Resumen de auditoría
        Label titleLabel = Ui.label("Resumen de auditoría", "section-title");
        titleLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");

        VBox statsBox = new VBox(10);
        lblEventosTotales = new Label("1,248");
        lblExitososPorc = new Label("98.7%");
        lblAdvertenciasCount = new Label("23");
        lblFallosCount = new Label("11");

        statsBox.getChildren().addAll(
            buildStatRow("🔵", "Eventos totales", lblEventosTotales),
            buildStatRow("🟢", "Eventos exitosos", lblExitososPorc),
            buildStatRow("🟡", "Advertencias", lblAdvertenciasCount),
            buildStatRow("🔴", "Fallos", lblFallosCount)
        );

        Separator sep1 = new Separator();

        // Exportar registros
        Label exportLabel = Ui.label("Exportar registros", "section-title");
        exportLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px; -fx-text-fill: #0f172a;");
        Label exportDesc = new Label("Descarga los registros de auditoría con los filtros aplicados.");
        exportDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        exportDesc.setWrapText(true);

        Button btnCsv = Ui.button("📊 Exportar a CSV", "toolbar-button");
        btnCsv.setDisable(!session.can("AUDIT:EXPORT"));
        btnCsv.setMaxWidth(Double.MAX_VALUE);
        btnCsv.setOnAction(e -> exportCsv());

        VBox exportBox = new VBox(8, exportLabel, exportDesc, btnCsv);

        Separator sep2 = new Separator();

        // Actividad sospechosa feed
        Label suspectLabel = Ui.label("Actividad sospechosa", "section-title");
        suspectLabel.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px; -fx-text-fill: #0f172a;");

        VBox feed = new VBox(10);
        feed.getChildren().addAll(
            buildFeedItem("#ef4444", "Intentos de login fallidos", "5 intentos desde IP 181.112.14.98\n19/05/2025 09:15"),
            buildFeedItem("#f59e0b", "Eliminación de documentos", "2 documentos eliminados por Ana Martínez\n19/05/2025 08:57"),
            buildFeedItem("#f59e0b", "Cambio de permisos masivo", "Permisos actualizados para 4 usuarios\n19/05/2025 07:42")
        );

        Hyperlink feedLink = new Hyperlink("Ver todas las alertas >");
        feedLink.setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold; -fx-font-size: 11px;");

        card.getChildren().addAll(titleLabel, statsBox, sep1, exportBox, sep2, suspectLabel, feed, feedLink);
        return card;
    }

    private HBox buildStatRow(String dot, String label, Label countRef) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dotLbl = new Label(dot);
        dotLbl.setStyle("-fx-font-size: 14px;");

        Label textLbl = new Label(label);
        textLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #475569;");

        countRef.setStyle("-fx-font-weight: 700; -fx-font-size: 12.5px; -fx-text-fill: #1e293b;");

        row.getChildren().addAll(dotLbl, textLbl, Ui.spacer(), countRef);
        return row;
    }

    private HBox buildFeedItem(String dotColor, String titleText, String detailText) {
        Circle dot = new Circle(4, Color.web(dotColor));
        VBox v = new VBox(2);
        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-weight: 700; -fx-font-size: 11px; -fx-text-fill: #1e293b;");
        Label detailLbl = new Label(detailText);
        detailLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b; -fx-wrap-text: true;");
        v.getChildren().addAll(titleLbl, detailLbl);

        HBox row = new HBox(8, dot, v);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private void applyFilters() {
        String searchVal = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String mod = cbModulo.getValue();
        String user = cbUsuario.getValue();
        String lvl = cbNivel.getValue();

        ObservableList<Map<String, String>> filtered = rows.stream().filter(r -> {
            String act = r.getOrDefault("accion", "").toLowerCase();
            String usr = r.getOrDefault("usuario", "").toLowerCase();
            boolean matchSearch = searchVal.isEmpty() || act.contains(searchVal) || usr.contains(searchVal);

            String modVal = "Sistema";
            if (act.contains("expediente") || act.contains("importacion")) modVal = "Importaciones";
            else if (act.contains("documento")) modVal = "Documentos";
            else if (act.contains("usuario")) modVal = "Usuarios";
            else if (act.contains("restriccion")) modVal = "Restricciones";
            else if (act.contains("catalogo")) modVal = "Catálogos";
            else if (act.contains("configuracion")) modVal = "Configuración";

            boolean matchMod = "Todos los módulos".equals(mod) || mod.equalsIgnoreCase(modVal);
            boolean matchUser = "Todos los usuarios".equals(user) || user.equalsIgnoreCase(r.get("usuario"));

            String res = "Éxito";
            if (act.contains("fallado") || act.contains("bloqueado") || act.contains("falló")) {
                res = "Fallido";
            } else if (act.contains("eliminación") || act.contains("elimino")) {
                res = "Advertencia";
            }
            boolean matchLvl = "Todos los niveles".equals(lvl) || lvl.equalsIgnoreCase(res);

            return matchSearch && matchMod && matchUser && matchLvl;
        }).collect(Collectors.toCollection(FXCollections::observableArrayList));

        table.setItems(filtered);
    }

    @Override
    protected void onDataLoaded() {
        javafx.application.Platform.runLater(() -> {
            applyFilters();
            long total = rows.size();
            long fallos = rows.stream().filter(r -> r.getOrDefault("accion", "").toLowerCase().contains("fallado") || r.getOrDefault("accion", "").toLowerCase().contains("falló")).count();
            long advertencias = rows.stream().filter(r -> r.getOrDefault("accion", "").toLowerCase().contains("eliminación") || r.getOrDefault("accion", "").toLowerCase().contains("elimino")).count();
            long exitosos = total - fallos - advertencias;

            if (lblEventosTotales != null) lblEventosTotales.setText(String.valueOf(total));
            if (lblExitososPorc != null) lblExitososPorc.setText(String.format("%.1f%%", total > 0 ? (exitosos * 100.0 / total) : 100.0));
            if (lblAdvertenciasCount != null) lblAdvertenciasCount.setText(String.valueOf(advertencias));
            if (lblFallosCount != null) lblFallosCount.setText(String.valueOf(fallos));
            if (lblEventosCountHeader != null) lblEventosCountHeader.setText("Registro de auditoría  (" + total + " eventos)");
        });
    }

    @Override
    protected void exportCsv() {
        java.io.File file = Ui.chooseSave(root.getScene() == null ? null : root.getScene().getWindow(), "Exportar CSV", "auditoria.csv");
        if (file == null) return;
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
            StringBuilder csv = new StringBuilder();
            csv.append("Fecha;Modulo;Evento;Usuario;IP;Resultado\n");
            for (Map<String, String> row : rows) {
                String act = row.getOrDefault("accion", "");
                String usr = row.getOrDefault("usuario", "");
                String fecha = row.getOrDefault("fecha", "");
                String ip = row.getOrDefault("ip", "127.0.0.1");
                
                String mod = "Sistema";
                if (act.contains("expediente") || act.contains("importacion")) mod = "Importaciones";
                else if (act.contains("documento")) mod = "Documentos";
                else if (act.contains("usuario")) mod = "Usuarios";
                else if (act.contains("restriccion")) mod = "Restricciones";
                else if (act.contains("catalogo")) mod = "Catálogos";
                else if (act.contains("configuracion")) mod = "Configuración";

                String res = "Éxito";
                if (act.contains("fallado") || act.contains("bloqueado") || act.contains("falló")) {
                    res = "Fallido";
                } else if (act.contains("eliminación") || act.contains("elimino")) {
                    res = "Advertencia";
                }
                
                csv.append(fecha).append(';')
                   .append(mod).append(';')
                   .append(act.replace(';', ',')).append(';')
                   .append(usr).append(';')
                   .append(ip).append(';')
                   .append(res).append('\n');
            }
            out.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Ui.info(title, "Auditoría exportada correctamente en formato CSV.");
        } catch (Exception e) {
            Ui.error(title, e.getMessage());
        }
    }
}
