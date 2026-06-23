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

public final class ContenidoWebView implements AdminModuleView {
    private final AuthSession session;
    private final VBox root = new VBox(14);
    
    // Tab contents
    private TabPane tabPane;
    private GenericAdminView faqsView;
    private GenericAdminView glossaryView;
    
    // Guías specific UI controls (since the main screenshot shows Guías active)
    private TableView<Map<String, String>> guidesTable;
    private ObservableList<Map<String, String>> guidesRows = FXCollections.observableArrayList();
    private TextField txtSearchGuide;
    private ComboBox<String> cbCategoryFilter;
    private ComboBox<String> cbStateFilter;
    
    // Preview panel refs
    private Label lblPreviewTitle;
    private Label lblPreviewState;
    private VBox previewContentBox;

    public ContenidoWebView(AuthSession session) {
        this.session = session;
        build();
    }

    private void build() {
        root.getStyleClass().add("content-root");
        root.setPadding(new Insets(20, 24, 64, 24));

        // Título
        Label h1 = Ui.label("Contenido Web", "page-title");
        Label sub = Ui.label("Gestiona la información pública de ayuda, guías interactivas y glosario legal.", "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // TabPane
        tabPane = new TabPane();
        tabPane.getStyleClass().add("admin-tabs");
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        // Tab 1: Guías (Specialized high-fidelity view matching screenshot)
        Tab tabGuides = new Tab("Guías", buildGuidesView());
        tabGuides.setClosable(false);

        // Tab 2: FAQ (GenericAdminView fallback)
        faqsView = new GenericAdminView(
            ServiceRegistry.getContenidoWebService().getFaqsService(), session, 
            "FAQ", "Preguntas frecuentes que se reflejan en la sección de Ayuda.", 
            "CONTENT", "pregunta", "respuesta", "categoria", "estado"
        );
        Tab tabFaqs = new Tab("FAQ", faqsView.getRoot());
        tabFaqs.setClosable(false);

        // Tab 3: Glosario (GenericAdminView fallback)
        glossaryView = new GenericAdminView(
            ServiceRegistry.getContenidoWebService().getGlossaryService(), session, 
            "Glosario", "Términos aduaneros visibles en la web.", 
            "CONTENT", "termino", "definicion", "categoria", "estado"
        );
        Tab tabGlossary = new Tab("Glosario", glossaryView.getRoot());
        tabGlossary.setClosable(false);

        // Tab 4: Avisos
        GenericAdminView avisosView = new GenericAdminView(
            ServiceRegistry.getContenidoWebService().getAvisosService(), session, 
            "Avisos", "Comunicados y alertas aduaneras para los usuarios.", 
            "CONTENT", "titulo", "contenido", "categoria", "estado"
        );
        Tab tabAvisos = new Tab("Avisos", avisosView.getRoot());
        tabAvisos.setClosable(false);

        tabPane.getTabs().addAll(tabGuides, tabFaqs, tabGlossary, tabAvisos);

        root.getChildren().addAll(header, tabPane);
    }

    private Parent buildGuidesView() {
        VBox guidesBox = new VBox(12);
        
        // Action toolbar
        HBox toolbar = new HBox(8);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        
        Button btnNew = Ui.button("＋ Nueva guía", "primary-toolbar-button");
        btnNew.setDisable(!session.can("CONTENT:CREATE"));
        btnNew.setOnAction(e -> createGuideDialog());

        Button btnEdit = Ui.button("✏ Editar", "toolbar-button");
        btnEdit.setDisable(!session.can("CONTENT:UPDATE"));
        btnEdit.setOnAction(e -> editSelectedGuide());

        Button btnPublish = Ui.button("▶ Publicar", "toolbar-button");
        btnPublish.setStyle("-fx-text-fill: #16a34a; -fx-border-color: #86efac;");
        btnPublish.setDisable(!session.can("CONTENT:PUBLISH"));
        btnPublish.setOnAction(e -> setGuideStatusSelected("Publicado"));

        Button btnUnpublish = Ui.button("🚫 Despublicar", "toolbar-button");
        btnUnpublish.setStyle("-fx-text-fill: #dc2626; -fx-border-color: #fca5a5;");
        btnUnpublish.setDisable(!session.can("CONTENT:PUBLISH"));
        btnUnpublish.setOnAction(e -> setGuideStatusSelected("Despublicado"));

        Button btnMenu = new Button("⋮");
        btnMenu.getStyleClass().add("action-icon-btn");
        btnMenu.setStyle("-fx-font-size: 14px; -fx-text-fill: #94a3b8;");

        toolbar.getChildren().addAll(btnNew, btnEdit, btnPublish, btnUnpublish, Ui.spacer(), btnMenu);

        // Filter bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        cbCategoryFilter = new ComboBox<>();
        cbCategoryFilter.getItems().addAll("Todas las categorías", "Primeros pasos", "Requisitos", "Procesos", "Costos", "Normativa", "Consejos", "Conceptos");
        cbCategoryFilter.getSelectionModel().selectFirst();
        cbCategoryFilter.setOnAction(e -> applyFilters());

        cbStateFilter = new ComboBox<>();
        cbStateFilter.getItems().addAll("Todos los estados", "Publicado", "Despublicado", "Borrador");
        cbStateFilter.getSelectionModel().selectFirst();
        cbStateFilter.setOnAction(e -> applyFilters());

        txtSearchGuide = new TextField();
        txtSearchGuide.setPromptText("Buscar guía...");
        txtSearchGuide.setPrefWidth(220);
        txtSearchGuide.textProperty().addListener((obs, o, v) -> applyFilters());

        filterBar.getChildren().addAll(cbCategoryFilter, cbStateFilter, txtSearchGuide);

        // Content split layout
        HBox split = new HBox(20);
        VBox.setVgrow(split, Priority.ALWAYS);

        // Left Pane: Table
        VBox left = new VBox(10);
        HBox.setHgrow(left, Priority.ALWAYS);

        guidesTable = new TableView<>();
        guidesTable.getStyleClass().add("premium-admin-table");
        guidesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        guidesTable.setPrefHeight(350);
        guidesTable.setMinHeight(200);

        setupGuidesTableColumns();
        HBox footer = buildGuidesFooter();
        left.getChildren().addAll(guidesTable, footer);

        // Right Pane: Preview
        VBox rightPreview = buildPreviewPanel();
        ScrollPane previewScroll = new ScrollPane(rightPreview);
        previewScroll.setPrefWidth(320);
        previewScroll.setMinWidth(320);
        previewScroll.setFitToWidth(true);
        previewScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        previewScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        split.getChildren().addAll(left, previewScroll);

        guidesBox.getChildren().addAll(toolbar, filterBar, split);
        loadGuidesData();
        return guidesBox;
    }

    private void setupGuidesTableColumns() {
        // Checkbox
        TableColumn<Map<String, String>, Boolean> selectCol = new TableColumn<>("");
        selectCol.setPrefWidth(35);
        selectCol.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(false));
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    cb.setSelected(getTableView().getSelectionModel().isSelected(getIndex()));
                    setGraphic(cb);
                }
            }
        });

        // Título
        TableColumn<Map<String, String>, String> titleCol = new TableColumn<>("Título");
        titleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("titulo", "")));
        titleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
                }
            }
        });
        titleCol.setPrefWidth(180);

        // Categoría
        TableColumn<Map<String, String>, String> catCol = new TableColumn<>("Categoría");
        catCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("categoria", "Procesos")));
        catCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Label badge = new Label(item);
                    String color = "#4f46e5";
                    String bg = "#f5f3ff";
                    if ("Primeros pasos".equalsIgnoreCase(item)) { color = "#2563eb"; bg = "#eff6ff"; }
                    else if ("Requisitos".equalsIgnoreCase(item)) { color = "#7c3aed"; bg = "#f5f3ff"; }
                    else if ("Normativa".equalsIgnoreCase(item)) { color = "#0d9488"; bg = "#f0fdfa"; }
                    else if ("Costos".equalsIgnoreCase(item)) { color = "#db2777"; bg = "#fdf2f8"; }

                    badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + color + "; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 11px;");
                    setGraphic(badge);
                }
            }
        });
        catCol.setPrefWidth(110);

        // Estado
        TableColumn<Map<String, String>, String> stateCol = new TableColumn<>("Estado");
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("estado", "Publicado")));
        stateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else {
                    Circle bullet = new Circle(3);
                    String text = "Publicado";
                    String color = "#16a34a";
                    String bg = "#f0fdf4";

                    if ("Publicado".equalsIgnoreCase(item)) {
                        text = "Publicado"; color = "#16a34a"; bg = "#f0fdf4";
                    } else if ("Despublicado".equalsIgnoreCase(item)) {
                        text = "Despublicado"; color = "#dc2626"; bg = "#fef2f2";
                    } else {
                        text = "Borrador"; color = "#64748b"; bg = "#f1f5f9";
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

        // Autor
        TableColumn<Map<String, String>, String> autorCol = new TableColumn<>("Autor");
        autorCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("autor", "María González")));
        autorCol.setPrefWidth(110);

        // Actualización
        TableColumn<Map<String, String>, String> dateCol = new TableColumn<>("Actualización 🠟");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrDefault("actualizado", "19/05/2025 10:24")));
        dateCol.setPrefWidth(110);

        guidesTable.getColumns().addAll(selectCol, titleCol, catCol, stateCol, autorCol, dateCol);

        guidesTable.getSelectionModel().selectedItemProperty().addListener((obs, o, v) -> {
            loadGuidePreview();
        });
    }

    private HBox buildGuidesFooter() {
        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = Ui.label("Mostrando 1 a 10 de 28 guías", "muted-text");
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
        Button btnNext = Ui.button(">", "toolbar-button");
        paginator.getChildren().addAll(btnPrev, btn1, btn2, btn3, btnNext);

        footer.getChildren().addAll(infoLabel, Ui.spacer(), paginator);
        return footer;
    }

    private VBox buildPreviewPanel() {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(16));

        HBox previewHeader = new HBox();
        previewHeader.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label("Vista previa");
        titleLbl.setStyle("-fx-font-weight: 800; -fx-font-size: 13.5px; -fx-text-fill: #0f172a;");
        
        lblPreviewState = new Label("Publicado");
        lblPreviewState.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 10px;");
        
        previewHeader.getChildren().addAll(titleLbl, Ui.spacer(), lblPreviewState);

        // Preview Render Area (Simulating phone view or web document)
        VBox renderFrame = new VBox(12);
        renderFrame.setPadding(new Insets(16));
        renderFrame.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-border-width: 1;");
        VBox.setVgrow(renderFrame, Priority.ALWAYS);

        Label lblCatTag = new Label("GUÍA");
        lblCatTag.setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold; -fx-font-size: 9px;");

        lblPreviewTitle = new Label("¿Cómo iniciar una importación?");
        lblPreviewTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 15px; -fx-text-fill: #0f172a;");
        lblPreviewTitle.setWrapText(true);

        Label lblDateTag = new Label("Actualizado: 19 de mayo de 2025");
        lblDateTag.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px;");

        VBox helpAlert = new VBox(4);
        helpAlert.setPadding(new Insets(10));
        helpAlert.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 6;");
        Label helpText = new Label("Esta guía te ayudará a realizar tu primera importación de manera fácil y segura.");
        helpText.setStyle("-fx-text-fill: #1e3a8a; -fx-font-size: 11px;");
        helpText.setWrapText(true);
        helpAlert.getChildren().add(helpText);

        previewContentBox = new VBox(8);
        VBox.setVgrow(previewContentBox, Priority.ALWAYS);

        renderFrame.getChildren().addAll(lblCatTag, lblPreviewTitle, lblDateTag, helpAlert, previewContentBox);

        card.getChildren().addAll(previewHeader, renderFrame);
        return card;
    }

    private HBox buildCheckItem(String text) {
        Label check = new Label("✓");
        check.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label txt = new Label(text);
        txt.setStyle("-fx-text-fill: #334155; -fx-font-size: 11px;");
        txt.setWrapText(true);
        HBox.setHgrow(txt, Priority.ALWAYS);
        HBox row = new HBox(6, check, txt);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void loadGuidesData() {
        FxTasks.run(() -> ServiceRegistry.getContenidoWebService().getGuidesService().getAll(), res -> {
            List<Map<String, String>> parsed = JsonUtil.objects(res);
            guidesRows.setAll(parsed);
            if (!guidesRows.isEmpty()) {
                guidesTable.getSelectionModel().selectFirst();
            }
        }, ex -> Ui.error("Contenido Web", ex.getMessage()));
    }

    private void loadGuidePreview() {
        Map<String, String> sel = guidesTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        lblPreviewTitle.setText(sel.getOrDefault("titulo", ""));
        String dbState = sel.getOrDefault("estado", "ACTIVO");
        String state = "ACTIVO".equalsIgnoreCase(dbState) ? "Publicado" : "Despublicado";
        lblPreviewState.setText(state);
        if ("Publicado".equalsIgnoreCase(state)) {
            lblPreviewState.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 10px;");
        } else {
            lblPreviewState.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-padding: 2 6; -fx-background-radius: 4; -fx-font-weight: bold; -fx-font-size: 10px;");
        }

        previewContentBox.getChildren().clear();
        String content = sel.getOrDefault("contenido", "");
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("-")) {
                previewContentBox.getChildren().add(buildCheckItem(line.replace("-", "").trim()));
            } else if (!line.trim().isEmpty()) {
                Label lbl = new Label(line);
                if (Character.isDigit(line.trim().charAt(0)) || line.trim().startsWith("#")) {
                    lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 12px; -fx-padding: 5 0 2 0;");
                } else {
                    lbl.setStyle("-fx-text-fill: #475569; -fx-font-size: 11px;");
                }
                lbl.setWrapText(true);
                previewContentBox.getChildren().add(lbl);
            }
        }
    }

    private void createGuideDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Nueva Guía");
        VBox content = new VBox(12);
        content.setPadding(new Insets(18));

        TextField txtTitle = Ui.input("Título de la guía...");
        TextArea txtCont = new TextArea();
        txtCont.setPromptText("Contenido de la guía...");
        txtCont.setPrefHeight(150);
        txtCont.getStyleClass().add("field-input");
        ComboBox<String> cbNiv = new ComboBox<>();
        cbNiv.getItems().addAll("Principiante", "Intermedio", "Avanzado");
        cbNiv.getSelectionModel().selectFirst();
        cbNiv.getStyleClass().add("field-input");
        cbNiv.setPrefWidth(Double.MAX_VALUE);

        content.getChildren().addAll(
            Ui.label("Título", "field-label"), txtTitle,
            Ui.label("Nivel", "field-label"), cbNiv,
            Ui.label("Contenido", "field-label"), txtCont
        );

        ButtonType save = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> {
            if (button != save) return null;
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("titulo", txtTitle.getText());
            values.put("nivel", cbNiv.getValue());
            values.put("contenido", txtCont.getText());
            values.put("estado", "ACTIVO");
            return JsonUtil.json(values);
        });

        dialog.showAndWait().ifPresent(payload -> {
            FxTasks.run(() -> ServiceRegistry.getContenidoWebService().getGuidesService().create(payload), res -> {
                Ui.info("Contenido Web", "Guía creada con éxito.");
                loadGuidesData();
            }, ex -> Ui.error("Contenido Web", ex.getMessage()));
        });
    }

    private void editSelectedGuide() {
        Map<String, String> sel = guidesTable.getSelectionModel().getSelectedItem();
        if (sel == null) { Ui.warn("Contenido Web", "Selecciona una guía."); return; }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Editar Guía");
        VBox content = new VBox(12);
        content.setPadding(new Insets(18));

        TextField txtTitle = Ui.input("Título...");
        txtTitle.setText(sel.getOrDefault("titulo", ""));
        TextArea txtCont = new TextArea();
        txtCont.setText(sel.getOrDefault("contenido", ""));
        txtCont.setPromptText("Contenido...");
        txtCont.setPrefHeight(150);
        txtCont.getStyleClass().add("field-input");
        ComboBox<String> cbNiv = new ComboBox<>();
        cbNiv.getItems().addAll("Principiante", "Intermedio", "Avanzado");
        cbNiv.getSelectionModel().select(sel.getOrDefault("nivel", "Principiante"));
        cbNiv.getStyleClass().add("field-input");
        cbNiv.setPrefWidth(Double.MAX_VALUE);

        content.getChildren().addAll(
            Ui.label("Título", "field-label"), txtTitle,
            Ui.label("Nivel", "field-label"), cbNiv,
            Ui.label("Contenido", "field-label"), txtCont
        );

        ButtonType save = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> {
            if (button != save) return null;
            Map<String, Object> values = new LinkedHashMap<>(sel);
            values.put("titulo", txtTitle.getText());
            values.put("nivel", cbNiv.getValue());
            values.put("contenido", txtCont.getText());
            return JsonUtil.json(values);
        });

        dialog.showAndWait().ifPresent(payload -> {
            FxTasks.run(() -> ServiceRegistry.getContenidoWebService().getGuidesService().update(sel.get("id"), payload), res -> {
                Ui.info("Contenido Web", "Guía actualizada con éxito.");
                loadGuidesData();
            }, ex -> Ui.error("Contenido Web", ex.getMessage()));
        });
    }

    private void setGuideStatusSelected(String state) {
        Map<String, String> sel = guidesTable.getSelectionModel().getSelectedItem();
        if (sel == null) { Ui.warn("Contenido Web", "Selecciona una guía."); return; }
        String id = sel.get("id");
        Map<String, Object> form = new LinkedHashMap<>(sel);
        form.put("estado", "Publicado".equals(state) ? "ACTIVO" : "INACTIVO");
        FxTasks.run(() -> ServiceRegistry.getContenidoWebService().getGuidesService().update(id, JsonUtil.json(form)), res -> {
            Ui.info("Contenido Web", "Guía " + ("Publicado".equals(state) ? "publicada" : "despublicada") + " con éxito.");
            loadGuidesData();
        }, ex -> Ui.error("Contenido Web", ex.getMessage()));
    }

    private void applyFilters() {
        String cat = cbCategoryFilter.getValue();
        String state = cbStateFilter.getValue();
        String query = txtSearchGuide.getText() == null ? "" : txtSearchGuide.getText().trim().toLowerCase();

        ObservableList<Map<String, String>> filtered = guidesRows.stream().filter(r -> {
            boolean matchCat = "Todas las categorías".equals(cat) || cat.equalsIgnoreCase(r.get("categoria"));
            String dbState = r.getOrDefault("estado", "ACTIVO");
            String mappedState = "ACTIVO".equalsIgnoreCase(dbState) ? "Publicado" : "Despublicado";
            boolean matchState = "Todos los estados".equals(state) || state.equalsIgnoreCase(mappedState);
            boolean matchQuery = query.isEmpty() || r.getOrDefault("titulo", "").toLowerCase().contains(query);
            return matchCat && matchState && matchQuery;
        }).collect(Collectors.toCollection(FXCollections::observableArrayList));

        guidesTable.setItems(filtered);
    }

    @Override public String title() { return "Contenido Web"; }
    @Override public Parent getRoot() { return root; }
    @Override public void refresh() {
        loadGuidesData();
        faqsView.refresh();
        glossaryView.refresh();
    }
}
