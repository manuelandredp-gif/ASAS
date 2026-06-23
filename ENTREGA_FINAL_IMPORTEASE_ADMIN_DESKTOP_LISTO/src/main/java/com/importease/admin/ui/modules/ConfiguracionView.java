package com.importease.admin.ui.modules;

import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.Ui;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.HashMap;
import java.util.Map;

public final class ConfiguracionView implements AdminModuleView {
    private final AuthSession session;
    private final AppConfig config;
    private final ScrollPane root = new ScrollPane();
    private final VBox container = new VBox(20);
    private VBox devDataCard;
    private String currentMode;

    // Form fields
    private Label lblModo;
    private Label lblVersion;
    private Label lblUsuario;
    private Label lblRol;
    private Label lblSessionState;

    private TextField txtApiUrl;
    private TextField txtTimeout;
    private ComboBox<String> cbTheme;
    private ComboBox<String> cbLanguage;
    private TextField txtCaptchaLength;
    private TextField txtMaxAttempts;
    private CheckBox chkCaptchaActive;

    public ConfiguracionView(AuthSession session, AppConfig config) {
        this.session = session;
        this.config = config;
        build();
    }

    @Override
    public String title() { return "Configuración"; }

    @Override
    public Parent getRoot() { return root; }

    private void build() {
        root.setContent(container);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        container.getStyleClass().add("content-root");
        container.setPadding(new Insets(24, 30, 64, 30));
        currentMode = config.getAppMode();

        // Header
        Label h1 = Ui.label("Configuración del Sistema", "page-title");
        Label sub = Ui.label("Gestiona variables locales, API y comportamientos del entorno DEV.", "page-subtitle");
        VBox header = new VBox(4, h1, sub);

        // Grid of Cards
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        // Add Cards
        grid.add(buildSystemStateCard(), 0, 0);
        grid.add(buildApiCard(), 0, 1);
        devDataCard = buildDevDataCard();
        boolean devMode = "DEV".equalsIgnoreCase(currentMode);
        devDataCard.setVisible(devMode);
        devDataCard.setManaged(devMode);
        grid.add(devDataCard, 1, 0);
        grid.add(buildPreferencesCard(), 1, 1);
        grid.add(buildSecurityCard(), 0, 2, 2, 1); // span two columns

        // Save bar
        HBox saveBar = new HBox(12);
        saveBar.setAlignment(Pos.CENTER_RIGHT);
        Button btnSave = Ui.button("Guardar Cambios", "primary-toolbar-button");
        btnSave.setDisable(!session.can("CONFIG:UPDATE"));
        btnSave.setOnAction(e -> saveConfigValues());
        saveBar.getChildren().addAll(btnSave);

        container.getChildren().addAll(header, grid, saveBar);
        refresh();
    }

    private VBox createCard(String title, Parent content) {
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setPadding(new Insets(18));
        Label cardTitle = Ui.label(title, "section-title");
        cardTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 14px; -fx-text-fill: #0f172a;");
        card.getChildren().addAll(cardTitle, new Separator(), content);
        return card;
    }

    private VBox buildSystemStateCard() {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);

        lblModo = new Label(currentMode != null ? currentMode : config.getAppMode());
        lblModo.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb;");
        lblVersion = new Label(config.getVersion());
        lblVersion.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        lblUsuario = new Label(session.getEmail());
        lblUsuario.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
        lblRol = new Label(session.getRoles().isEmpty() ? "SUPER_ADMIN" : String.join(", ", session.getRoles()));
        lblRol.setStyle("-fx-font-weight: bold; -fx-text-fill: #8b5cf6;");
        
        Circle dot = new Circle(4, Color.web("#10b981"));
        Label stateLbl = new Label("En línea");
        stateLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #10b981;");
        HBox stateBox = new HBox(6, dot, stateLbl);
        stateBox.setAlignment(Pos.CENTER_LEFT);

        g.add(Ui.label("Modo actual:", "muted-text"), 0, 0); g.add(lblModo, 1, 0);
        g.add(Ui.label("Versión del cliente:", "muted-text"), 0, 1); g.add(lblVersion, 1, 1);
        g.add(Ui.label("Usuario activo:", "muted-text"), 0, 2); g.add(lblUsuario, 1, 2);
        g.add(Ui.label("Rol asignado:", "muted-text"), 0, 3); g.add(lblRol, 1, 3);
        g.add(Ui.label("Estado de sesión:", "muted-text"), 0, 4); g.add(stateBox, 1, 4);

        return createCard("Estado del Sistema", g);
    }

    private VBox buildApiCard() {
        VBox layout = new VBox(8);
        txtApiUrl = Ui.input("URL de API base...");
        txtApiUrl.getStyleClass().add("field-input");
        
        txtTimeout = Ui.input("Timeout en ms...");
        txtTimeout.getStyleClass().add("field-input");

        Button btnTest = Ui.button("Probar Conexión API", "toolbar-button");
        btnTest.setMaxWidth(Double.MAX_VALUE);
        btnTest.setOnAction(e -> {
            FxTasks.run(() -> ServiceRegistry.getConfiguracionService().testConnection(),
                    res -> Ui.info("API Health Check", res),
                    ex -> Ui.error("API Health Check", ex.getMessage()));
        });

        layout.getChildren().addAll(
            Ui.label("API Base URL (Producción)", "field-label"), txtApiUrl,
            Ui.label("Timeout de Petición (ms)", "field-label"), txtTimeout,
            btnTest
        );
        return createCard("API / Producción", layout);
    }

    private VBox buildDevDataCard() {
        VBox layout = new VBox(10);
        
        Button btnClean = Ui.button("🗑 Limpiar datos DEV", "toolbar-button");
        btnClean.setStyle("-fx-text-fill: #dc2626;");
        btnClean.setMaxWidth(Double.MAX_VALUE);
        btnClean.setOnAction(e -> {
            if (Ui.confirm("Limpiar Datos DEV", "¿Está seguro de que desea limpiar por completo todos los datos en memoria? Esta acción dejará las tablas vacías.")) {
                FxTasks.run(() -> {
                    ServiceRegistry.getConfiguracionService().clearDevData();
                    return null;
                }, res -> Ui.info("Datos DEV", "Base de datos en memoria limpiada por completo."),
                   ex -> Ui.error("Datos DEV", ex.getMessage()));
            }
        });

        Button btnRestore = Ui.button("🔄 Restaurar datos de prueba", "toolbar-button");
        btnRestore.setMaxWidth(Double.MAX_VALUE);
        btnRestore.setOnAction(e -> {
            if (Ui.confirm("Restaurar Datos DEV", "¿Está seguro de que desea restaurar todos los datos de prueba DEV? Se sobrescribirá el estado actual.")) {
                FxTasks.run(() -> {
                    ServiceRegistry.getConfiguracionService().restoreDevData();
                    return null;
                }, res -> Ui.info("Datos DEV", "Todos los datos de prueba DEV han sido restaurados exitosamente."),
                   ex -> Ui.error("Datos DEV", ex.getMessage()));
            }
        });

        Button btnExport = Ui.button("📤 Exportar datos de simulación", "toolbar-button");
        btnExport.setMaxWidth(Double.MAX_VALUE);
        btnExport.setOnAction(e -> {
            FxTasks.run(() -> ServiceRegistry.getConfiguracionService().exportDevData(),
                filename -> Ui.info("Datos DEV", "Datos de simulación local exportados exitosamente a: reports/" + filename),
                ex -> Ui.error("Datos DEV", ex.getMessage()));
        });

        layout.getChildren().addAll(
            Ui.label("Control del Almacenamiento Local Temporal", "muted-text"),
            btnClean, btnRestore, btnExport
        );
        return createCard("Datos DEV (Desarrollo)", layout);
    }

    private VBox buildPreferencesCard() {
        VBox layout = new VBox(8);
        cbTheme = new ComboBox<>();
        cbTheme.getItems().addAll("Premium Slate Glass", "Light Minimalist", "Dark Horizon");
        cbTheme.getSelectionModel().selectFirst();
        cbTheme.getStyleClass().add("field-input");
        cbTheme.setPrefWidth(Double.MAX_VALUE);

        cbLanguage = new ComboBox<>();
        cbLanguage.getItems().addAll("Español (América Latina)", "English (United States)");
        cbLanguage.getSelectionModel().selectFirst();
        cbLanguage.getStyleClass().add("field-input");
        cbLanguage.setPrefWidth(Double.MAX_VALUE);

        layout.getChildren().addAll(
            Ui.label("Tema Visual Activo", "field-label"), cbTheme,
            Ui.label("Idioma del Sistema", "field-label"), cbLanguage
        );
        return createCard("Preferencias Visuales", layout);
    }

    private VBox buildSecurityCard() {
        GridPane layout = new GridPane();
        layout.setHgap(15);
        layout.setVgap(10);

        txtCaptchaLength = Ui.input("Longitud...");
        txtCaptchaLength.getStyleClass().add("field-input");

        txtMaxAttempts = Ui.input("Intentos...");
        txtMaxAttempts.getStyleClass().add("field-input");

        chkCaptchaActive = new CheckBox("Validar código captcha alfanumérico obligatoriamente");
        chkCaptchaActive.setSelected(true);
        chkCaptchaActive.getStyleClass().add("login-check");

        layout.add(Ui.label("Longitud del Captcha", "field-label"), 0, 0);
        layout.add(txtCaptchaLength, 0, 1);
        layout.add(Ui.label("Intentos Fallidos Permitidos", "field-label"), 1, 0);
        layout.add(txtMaxAttempts, 1, 1);
        layout.add(chkCaptchaActive, 0, 2, 2, 1);

        return createCard("Seguridad y Autenticación", layout);
    }

    @Override
    public void refresh() {
        FxTasks.run(() -> ServiceRegistry.getConfiguracionService().getConfig(),
            res -> loadConfigValues(res),
            ex -> Ui.error("Configuración", ex.getMessage()));
    }

    private void loadConfigValues(String json) {
        Map<String, String> fields = JsonUtil.fields(json);
        currentMode = fields.getOrDefault("app.mode", config.getAppMode());
        if (lblModo != null) {
            lblModo.setText(currentMode);
        }
        txtApiUrl.setText(fields.getOrDefault("api.baseUrl", "http://localhost:8082/Importease"));
        txtTimeout.setText(fields.getOrDefault("security.sessionTimeout", "1800"));
        txtCaptchaLength.setText(fields.getOrDefault("security.captchaLength", "5"));
        txtMaxAttempts.setText("5"); // default attempt limit
        chkCaptchaActive.setSelected(true);
        cbTheme.getSelectionModel().select(fields.getOrDefault("theme.current", "Premium Slate Glass"));

        boolean devMode = "DEV".equalsIgnoreCase(currentMode);
        if (devDataCard != null) {
            devDataCard.setVisible(devMode);
            devDataCard.setManaged(devMode);
        }
    }

    private void saveConfigValues() {
        Map<String, Object> map = new HashMap<>();
        map.put("app.name", "ImportEase Admin Desktop");
        map.put("app.version", "1.2.0");
        map.put("app.mode", currentMode != null ? currentMode : config.getAppMode());
        map.put("api.baseUrl", txtApiUrl.getText());
        map.put("security.sessionTimeout", Integer.parseInt(txtTimeout.getText().replaceAll("\\D", "")));
        map.put("security.captchaLength", Integer.parseInt(txtCaptchaLength.getText().replaceAll("\\D", "")));
        map.put("feature.allowLocalDbExport", true);
        map.put("theme.current", cbTheme.getSelectionModel().getSelectedItem());

        String json = JsonUtil.json(map);
        FxTasks.run(() -> {
            ServiceRegistry.getConfiguracionService().saveConfig(json);
            return null;
        }, res -> Ui.info(title(), "Configuración guardada exitosamente."),
           ex -> Ui.error(title(), ex.getMessage()));
    }
}
