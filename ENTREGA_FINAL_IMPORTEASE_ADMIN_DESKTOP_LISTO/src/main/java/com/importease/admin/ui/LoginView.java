package com.importease.admin.ui;

import com.importease.admin.api.ApiException;
import com.importease.admin.api.ApiResponse;
import com.importease.admin.api.EndpointRegistry;
import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.util.FxTasks;
import com.importease.admin.util.JsonUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.application.Platform;
import javafx.scene.shape.*;

import java.util.*;
import java.util.function.Consumer;

/**
 * Vista de login administrativo – diseño compacto y responsive.
 * Optimizado para funcionar perfectamente en 1366×768 sin scroll vertical.
 */
public final class LoginView {
    private final AppConfig config;
    private final Consumer<AuthSession> onLogin;
    private final StackPane root;

    private TextField emailField;
    private PasswordField passwordField;
    private TextField visiblePasswordField;
    private CheckBox rememberMe;
    private TextField captchaField;
    private StackPane captchaImageBox;
    private VBox captchaPanel;
    private HBox errorBox;
    private Label errorLabel;
    private Button loginButton;
    private Button reloadCaptchaButton;
    private String captchaId;
    private boolean passwordVisible;

    public LoginView(AppConfig config, Consumer<AuthSession> onLogin) {
        this.config = config;
        this.onLogin = onLogin;
        this.root = new StackPane();

        HBox mainLayout = build();
        // maxSize(MAX_VALUE) permite que el StackPane redimensione el HBox
        // para llenar el 100% del espacio disponible, sin bindings circulares.
        mainLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        root.getChildren().add(mainLayout);
        
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(800), root);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();

        Platform.runLater(this::loadCaptcha);
    }

    public Parent getRoot() { return root; }

    /* ════════════════════════════════════════════════════════════════
       LAYOUT PRINCIPAL: HBox con panel izquierdo + panel derecho
       ════════════════════════════════════════════════════════════════ */

    private HBox build() {
        HBox pane = new HBox();
        pane.getStyleClass().add("login-root");
        Node leftPanel = buildLeft();
        Node rightPanel = buildRight();
        pane.getChildren().addAll(leftPanel, rightPanel);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        return pane;
    }

    /* ════════════════════════════════════════════════════════════════
       PANEL IZQUIERDO: marca, titular, ilustración, footer
       ════════════════════════════════════════════════════════════════ */

    private Node buildLeft() {
        VBox left = new VBox();
        left.getStyleClass().add("login-left-panel");
        left.setPrefWidth(480);
        left.setMinWidth(340);
        left.setMaxWidth(540);
        left.setPadding(new Insets(36, 28, 20, 36));

        // ── Logo + marca ──
        HBox brand = new HBox(12, buildLogoMark(),
                new VBox(2, Ui.label("ImportEase", "brand-title"),
                            Ui.label("Admin", "brand-subtitle")));
        brand.setAlignment(Pos.CENTER_LEFT);

        // ── Titular y descripción ──
        // setMinHeight(USE_PREF_SIZE) = CLAVE para evitar truncamiento con "..."
        // setMinWidth(0) = permite que el texto haga wrap sin expandir el VBox
        Label headlineLabel = Ui.label("Gestiona ImportEase\ncon seguridad", "login-headline");
        headlineLabel.setMinHeight(Region.USE_PREF_SIZE);
        headlineLabel.setMinWidth(0);

        Label copyLabel = Ui.label(
                "Accede al sistema administrativo para gestionar importaciones, "
              + "documentos, usuarios y más, con total control y trazabilidad.",
                "login-copy");
        copyLabel.setMinHeight(Region.USE_PREF_SIZE);
        copyLabel.setMinWidth(0);

        VBox headline = new VBox(10, headlineLabel, copyLabel);
        headline.setPadding(new Insets(28, 0, 0, 0));

        // ── Ilustración vectorial ──
        Node illustration = buildVectorIllustration();

        // ── Spacer flexible ──
        Region spacer = Ui.spacer();

        // ── Footer ──
        Label footerCopy = Ui.label("© 2025 ImportEase. Todos los derechos reservados.", "login-footer-text");
        footerCopy.setMinHeight(Region.USE_PREF_SIZE);
        Label footerLink = Ui.label("¿Necesitas ayuda?  Contactar soporte →", "footer-link");
        footerLink.setMinHeight(Region.USE_PREF_SIZE);
        VBox footer = new VBox(4, footerCopy, footerLink);
        footer.setAlignment(Pos.CENTER_LEFT);

        left.getChildren().addAll(brand, headline, illustration, spacer, footer);
        VBox.setVgrow(spacer, Priority.ALWAYS);

        return left;
    }

    /* ════════════════════════════════════════════════════════════════
       PANEL DERECHO: card de login (SIN ScrollPane)
       ════════════════════════════════════════════════════════════════ */

    private Node buildRight() {
        StackPane right = new StackPane();
        right.getStyleClass().add("login-right-panel");
        right.setMinWidth(0);
        right.setMinHeight(0);
        right.setPadding(new Insets(12, 24, 12, 24));

        // ── Card compacta: spacing 8, padding vía CSS 20/28/14/28 ──
        VBox card = new VBox(8);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(480);
        card.setMinWidth(300);
        card.setPrefWidth(460);

        // ── Título y subtítulo ──
        Label title = Ui.label("Iniciar sesión", "login-card-title");
        Label subtitle = Ui.label("Ingresa tus credenciales para continuar", "login-card-subtitle");

        // ── Campo email ──
        emailField = new TextField();
        emailField.setPromptText("ejemplo@empresa.com");
        emailField.setText(config.getRememberedEmail());
        emailField.setOnAction(e -> passwordField.requestFocus());
        HBox emailContainer = createInputGroup(
            "M 2 4 L 22 4 C 23.1 4 24 4.9 24 6 L 24 18 C 24 19.1 23.1 20 22 20 L 2 20 C 0.9 20 0 19.1 0 18 L 0 6 C 0 4.9 0.9 4 2 4 Z M 4 7 L 12 12 L 20 7 M 2 8.5 L 2 18 L 22 18 L 22 8.5 L 12 14.5 Z",
            emailField);

        // ── Campo contraseña con toggle de visibilidad ──
        passwordField = new PasswordField();
        passwordField.setPromptText("Ingresa tu contraseña");
        passwordField.getStyleClass().addAll("login-input-field", "transparent-input");
        passwordField.setOnAction(e -> captchaField.requestFocus());

        visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Ingresa tu contraseña");
        visiblePasswordField.getStyleClass().addAll("login-input-field", "transparent-input");
        visiblePasswordField.setManaged(false);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setOnAction(e -> captchaField.requestFocus());

        StackPane passwordStack = new StackPane(passwordField, visiblePasswordField);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);

        Button eyeBtn = new Button();
        eyeBtn.getStyleClass().add("login-eye-button");
        SVGPath eyeIcon = new SVGPath();
        eyeIcon.setContent("M 12 4.5 C 7 4.5 2.73 7.61 1 12 C 2.73 16.39 7 19.5 12 19.5 C 17 19.5 21.27 16.39 23 12 C 21.27 7.61 17 4.5 12 4.5 Z M 12 17 C 9.24 17 7 14.76 7 12 C 7 9.24 9.24 7 12 7 C 14.76 7 17 9.24 17 12 C 17 14.76 14.76 17 12 17 Z M 12 9 C 10.34 9 9 10.34 9 12 C 9 13.66 10.34 15 12 15 C 13.66 15 15 13.66 15 12 C 15 10.34 13.66 9 12 9 Z");
        eyeIcon.setFill(Color.web("#94a3b8"));
        eyeBtn.setGraphic(eyeIcon);
        eyeBtn.setCursor(javafx.scene.Cursor.HAND);
        eyeBtn.setOnAction(e -> togglePassword(eyeIcon));

        HBox passwordContainer = new HBox(8);
        passwordContainer.getStyleClass().add("login-input-container");
        passwordContainer.setAlignment(Pos.CENTER_LEFT);

        SVGPath lockIcon = new SVGPath();
        lockIcon.setContent("M 12 2 A 5 5 0 0 0 7 7 L 7 10 L 5 10 A 2 2 0 0 0 3 12 L 3 22 A 2 2 0 0 0 5 24 L 19 24 A 2 2 0 0 0 21 22 L 21 12 A 2 2 0 0 0 19 10 L 17 10 L 17 7 A 5 5 0 0 0 12 2 Z M 12 4 A 3 3 0 0 1 15 7 L 15 10 L 9 10 L 9 7 A 3 3 0 0 1 12 4 Z M 12 14 A 2 2 0 0 1 14 16 C 14 17.1 13 18 12 18.5 L 12 21 L 10 21 L 10 18.5 C 9 18 8 17.1 8 16 A 2 2 0 0 1 12 14 Z");
        lockIcon.setFill(Color.web("#94a3b8"));
        passwordContainer.getChildren().addAll(lockIcon, passwordStack, eyeBtn);

        passwordField.focusedProperty().addListener((obs, o, v) ->
            passwordContainer.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("focused"), v || visiblePasswordField.isFocused()));
        visiblePasswordField.focusedProperty().addListener((obs, o, v) ->
            passwordContainer.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("focused"), v || passwordField.isFocused()));

        // ── Recordarme + Olvidaste contraseña ──
        rememberMe = new CheckBox("Recordarme");
        rememberMe.getStyleClass().add("login-check");
        if (!emailField.getText().isBlank()) rememberMe.setSelected(true);
        Hyperlink forgot = new Hyperlink("¿Olvidaste tu contraseña?");
        forgot.getStyleClass().add("login-link");
        forgot.setOnAction(e -> showResetDialog());
        HBox options = new HBox(10, rememberMe, Ui.spacer(), forgot);
        options.setAlignment(Pos.CENTER_LEFT);

        // ── Panel captcha ──
        captchaPanel = buildCaptchaPanel();

        // ── Error inline ──
        errorBox = new HBox(8);
        errorBox.getStyleClass().add("login-error-box");
        errorBox.setAlignment(Pos.CENTER_LEFT);
        errorBox.setVisible(false);
        errorBox.setManaged(false);

        SVGPath warnIcon = new SVGPath();
        warnIcon.setContent("M 12 2 L 1 21 H 23 Z M 12 17 A 1.5 1.5 0 1 1 12 14 A 1.5 1.5 0 0 1 12 17 M 11 8 H 13 V 13 H 11 Z");
        warnIcon.setFill(Color.web("#dc2626"));

        errorLabel = new Label();
        errorLabel.getStyleClass().add("login-error-text");
        errorLabel.setWrapText(true);
        errorLabel.setMinWidth(0);
        errorLabel.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(errorLabel, Priority.ALWAYS);
        errorBox.getChildren().addAll(warnIcon, errorLabel);

        // ── Botón Ingresar ──
        loginButton = new Button("Ingresar");
        loginButton.getStyleClass().add("login-primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        SVGPath btnLock = new SVGPath();
        btnLock.setContent("M 12 2 A 4 4 0 0 0 8 6 V 9 H 6 A 2 2 0 0 0 4 11 V 20 A 2 2 0 0 0 6 22 H 18 A 2 2 0 0 0 20 20 V 11 A 2 2 0 0 0 18 9 H 16 V 6 A 4 4 0 0 0 12 2 Z M 10 6 A 2 2 0 0 1 14 6 V 9 H 10 Z");
        btnLock.setFill(Color.WHITE);
        loginButton.setGraphic(btnLock);
        loginButton.setGraphicTextGap(8);
        loginButton.setOnAction(e -> attemptLogin());

        // ── Botón Restablecer ──
        Button resetButton = new Button("Restablecer acceso");
        resetButton.getStyleClass().add("login-secondary-button");
        resetButton.setMaxWidth(Double.MAX_VALUE);
        SVGPath btnUser = new SVGPath();
        btnUser.setContent("M 12 12 A 4 4 0 1 0 12 4 A 4 4 0 0 0 12 12 Z M 12 14 C 7.6 14 4 17.6 4 22 H 20 C 20 17.6 16.4 14 12 14 Z");
        btnUser.setFill(Color.web("#0f5bff"));
        resetButton.setGraphic(btnUser);
        resetButton.setGraphicTextGap(8);
        resetButton.setOnAction(e -> showResetDialog());

        // ── Caja de seguridad ──
        HBox security = new HBox(10);
        security.getStyleClass().add("login-security-box");
        security.setAlignment(Pos.CENTER_LEFT);

        SVGPath shieldCheck = new SVGPath();
        shieldCheck.setContent("M 12 2 L 2 5 V 12 C 2 17 6 21 12 22.5 C 18 21 22 17 22 12 V 5 L 12 2 Z M 9 14.5 L 6.5 12 L 7.5 11 L 9 12.5 L 14.5 7 L 15.5 8 Z");
        shieldCheck.setFill(Color.web("#2563eb"));

        Label secText = new Label("Tu seguridad es nuestra prioridad. Conexiones cifradas y protegidas.");
        secText.getStyleClass().add("security-text");
        secText.setWrapText(true);
        secText.setMinWidth(0);
        secText.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(secText, Priority.ALWAYS);
        security.getChildren().addAll(shieldCheck, secText);

        // ── Texto autorización ──
        Label authorized = Ui.label("🔒  Solo para personal autorizado", "authorized-text");
        authorized.setAlignment(Pos.CENTER);

        // ══ Ensamblar card ══
        card.getChildren().addAll(
                title, subtitle,
                fieldGroup("Correo electrónico", emailContainer),
                fieldGroup("Contraseña", passwordContainer),
                options,
                captchaPanel,
                errorBox,
                loginButton,
                resetButton,
                security,
                authorized
        );

        right.getChildren().add(card);
        return right;
    }

    /* ════════════════════════════════════════════════════════════════
       COMPONENTES AUXILIARES
       ════════════════════════════════════════════════════════════════ */

    private Node fieldGroup(String label, Node field) {
        return new VBox(6, Ui.label(label, "field-label"), field);
    }

    private HBox createInputGroup(String iconSvgPath, TextField field) {
        HBox container = new HBox(10);
        container.getStyleClass().add("login-input-container");
        container.setAlignment(Pos.CENTER_LEFT);

        SVGPath icon = new SVGPath();
        icon.setContent(iconSvgPath);
        icon.setFill(Color.web("#94a3b8"));

        field.getStyleClass().addAll("login-input-field", "transparent-input");
        HBox.setHgrow(field, Priority.ALWAYS);
        container.getChildren().addAll(icon, field);

        field.focusedProperty().addListener((obs, o, v) ->
            container.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("focused"), v));

        return container;
    }

    /* ════════════════════════════════════════════════════════════════
       CAPTCHA COMPACTO
       ════════════════════════════════════════════════════════════════ */

    private VBox buildCaptchaPanel() {
        VBox box = new VBox(8);
        box.getStyleClass().add("captcha-panel");

        Label capTitle = Ui.label("Verificación de seguridad", "captcha-title");
        Label capHint = Ui.label("Escribe el código que ves en la imagen para continuar.", "captcha-hint");
        VBox capHeader = new VBox(2, capTitle, capHint);

        captchaImageBox = new StackPane(Ui.label("Cargando captcha...", "captcha-placeholder"));
        captchaImageBox.getStyleClass().add("captcha-image-box");
        captchaImageBox.setMinHeight(48);
        captchaImageBox.setPrefHeight(48);

        reloadCaptchaButton = new Button();
        reloadCaptchaButton.getStyleClass().add("captcha-reload-button");
        reloadCaptchaButton.setDisable(true);
        SVGPath reloadIcon = new SVGPath();
        reloadIcon.setContent("M 12 4 A 8 8 0 1 0 20 12 H 17 A 5 5 0 1 1 12 7 C 13.9 7 15.6 8 16.5 9.5 L 14 12 H 22 V 4 Z");
        reloadIcon.setFill(Color.web("#0f5bff"));
        reloadCaptchaButton.setGraphic(reloadIcon);
        reloadCaptchaButton.setOnAction(e -> loadCaptcha());

        HBox captchaVisual = new HBox(10, captchaImageBox, reloadCaptchaButton);
        captchaVisual.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(captchaImageBox, Priority.ALWAYS);

        captchaField = new TextField();
        captchaField.setPromptText("Escribe el código de seguridad");
        captchaField.setDisable(true);
        captchaField.setOnAction(e -> attemptLogin());

        HBox captchaInputContainer = createInputGroup(
            "M 12 2 L 2 5 V 12 C 2 17 6 21 12 22.5 C 18 21 22 17 22 12 V 5 L 12 2 Z M 10 15 L 6.5 11.5 L 8 10 L 10 12 L 16 6 L 17.5 7.5 Z",
            captchaField);
        captchaInputContainer.getStyleClass().add("captcha-input-container");

        box.getChildren().addAll(capHeader, captchaVisual, captchaInputContainer);
        return box;
    }

    /* ════════════════════════════════════════════════════════════════
       CARGA DE CAPTCHA — AUTO AL INICIO, RETRY SIEMPRE ACTIVO
       ════════════════════════════════════════════════════════════════ */

    private void loadCaptcha() {
        captchaImageBox.getChildren().setAll(Ui.label("Cargando captcha...", "captcha-placeholder"));
        captchaField.setDisable(true);
        reloadCaptchaButton.setDisable(true);
        setReloadIconColor("#94a3b8");

        FxTasks.run(() -> com.importease.admin.service.ServiceRegistry.getAuthService().getCaptcha(), info -> {
            captchaId = info.getCaptchaId();
            String image = info.getImageBase64();
            if (image == null || image.isBlank()) {
                captchaImageBox.getChildren().setAll(Ui.label("Captcha no disponible", "captcha-placeholder"));
            } else {
                try {
                    ImageView iv = Ui.imageFromBase64(image, 160, 48);
                    javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(160, 48);
                    clip.setArcWidth(16);
                    clip.setArcHeight(16);
                    iv.setClip(clip);
                    captchaImageBox.getChildren().setAll(iv);
                } catch (Exception ex) {
                    captchaImageBox.getChildren().setAll(Ui.label("Captcha recibido", "captcha-placeholder"));
                }
            }
            captchaField.clear();
            captchaField.setDisable(false);
            reloadCaptchaButton.setDisable(false);
            setReloadIconColor("#0f5bff");
        }, ex -> {
            showCaptchaError(friendly(ex));
        });
    }

    /** Muestra error en captcha y MANTIENE el botón recargar ACTIVO para reintentar. */
    private void showCaptchaError(String message) {
        captchaId = null;
        captchaField.clear();
        captchaField.setDisable(true);
        // Botón recargar SIEMPRE activo para reintentar
        reloadCaptchaButton.setDisable(false);
        setReloadIconColor("#0f5bff");
        captchaImageBox.getChildren().setAll(
            Ui.label("Error al cargar. Pulsa ↻", "captcha-placeholder"));
        showInlineError(message);
    }

    private void setReloadIconColor(String hex) {
        if (reloadCaptchaButton.getGraphic() instanceof SVGPath svg) {
            svg.setFill(Color.web(hex));
        }
    }

    /* ════════════════════════════════════════════════════════════════
       INTENTO DE LOGIN
       ════════════════════════════════════════════════════════════════ */

    private void attemptLogin() {
        hideInlineError();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String pass = passwordVisible ? visiblePasswordField.getText() : passwordField.getText();
        String captcha = captchaField.getText() == null ? "" : captchaField.getText().trim();

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            showInlineError("Ingresa un correo electrónico válido."); return;
        }
        if (pass == null || pass.isBlank()) {
            showInlineError("Ingresa tu contraseña."); return;
        }
        if (captchaId == null) {
            showInlineError("No se pudo cargar el captcha. Reintenta antes de iniciar sesión."); return;
        }
        if (captcha.isBlank()) {
            showInlineError("Completa el código de seguridad."); return;
        }

        setLoading(true);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("email", email);
        payload.put("password", pass);
        payload.put("captchaId", captchaId);
        payload.put("captchaAnswer", captcha);
        payload.put("rememberMe", rememberMe.isSelected());

        FxTasks.run(() -> com.importease.admin.service.ServiceRegistry.getAuthService().login(email, pass, captchaId, captcha), resJson -> {
            setLoading(false);
            if (rememberMe.isSelected()) config.setRememberedEmail(email);
            else config.setRememberedEmail("");
            AuthSession session = sessionFrom(resJson, email);
            if (!session.hasAnyRole("SUPER_ADMIN", "ADMIN", "OPERADOR_ADUANERO",
                    "REVISOR_DOCUMENTAL", "GESTOR_CATALOGOS", "GESTOR_CONTENIDO", "AUDITOR")) {
                showInlineError("No tienes permisos para acceder al escritorio administrativo.");
                return;
            }
            onLogin.accept(session);
        }, ex -> {
            setLoading(false);
            loadCaptcha();
            showInlineError(friendly(ex));
        });
    }

    /* ════════════════════════════════════════════════════════════════
       SESIÓN Y EXTRACCIÓN DE ROLES
       ════════════════════════════════════════════════════════════════ */

    private AuthSession sessionFrom(String body, String fallbackEmail) {
        String email = Optional.ofNullable(JsonUtil.value(body, "email")).orElse(fallbackEmail);
        String name = Optional.ofNullable(JsonUtil.value(body, "nombre")).orElse(JsonUtil.value(body, "displayName"));
        String rolesText = Optional.ofNullable(JsonUtil.value(body, "roles")).orElse(body);
        String permsText = Optional.ofNullable(JsonUtil.value(body, "permisos")).orElse(body);
        Set<String> roles = extractTokens(rolesText, List.of("SUPER_ADMIN", "ADMIN", "OPERADOR_ADUANERO",
                "REVISOR_DOCUMENTAL", "GESTOR_CATALOGOS", "GESTOR_CONTENIDO", "AUDITOR", "IMPORTADOR"));
        Set<String> perms = extractPermissions(permsText);
        if (roles.isEmpty() && body.contains("ADMIN")) roles.add("ADMIN");
        return new AuthSession(email, name, roles, perms);
    }

    private Set<String> extractTokens(String text, List<String> known) {
        Set<String> out = new HashSet<>();
        if (text == null) return out;
        for (String k : known) if (text.contains(k)) out.add(k);
        return out;
    }

    private Set<String> extractPermissions(String text) {
        Set<String> out = new HashSet<>();
        if (text == null) return out;
        String[] bases = {"USERS","ROLES","EXPEDIENTS","DOCUMENTS","RESTRICTIONS","CATALOGS","CONTENT","AUDIT","REPORTS","CONFIG","DASHBOARD"};
        String[] acts = {"VIEW","CREATE","UPDATE","DELETE","BLOCK","RESET_PASSWORD","APPROVE","OBSERVE","REJECT","DOWNLOAD","EXPORT"};
        for (String b : bases) for (String a : acts) if (text.contains(b + ":" + a)) out.add(b + ":" + a);
        return out;
    }

    /* ════════════════════════════════════════════════════════════════
       MODAL DE RESTABLECIMIENTO DE ACCESO
       ════════════════════════════════════════════════════════════════ */

    private void showResetDialog() {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.6);");

        VBox dialogCard = new VBox(16);
        dialogCard.getStyleClass().add("modal-card");
        dialogCard.setMaxSize(420, 320);
        dialogCard.setPadding(new Insets(28));

        Label title = Ui.label("Restablecer acceso", "dialog-title");
        Label desc = Ui.label("Ingresa tu correo institucional para recibir instrucciones de recuperación.", "dialog-copy");
        desc.setWrapText(true);
        desc.setMinHeight(Region.USE_PREF_SIZE);

        TextField emailInput = new TextField();
        emailInput.setPromptText("correo@empresa.com");
        emailInput.setText(emailField.getText());
        HBox emailInputContainer = createInputGroup(
            "M 2 4 L 22 4 C 23.1 4 24 4.9 24 6 L 24 18 C 24 19.1 23.1 20 22 20 L 2 20 C 0.9 20 0 19.1 0 18 L 0 6 C 0 4.9 0.9 4 2 4 Z M 4 7 L 12 12 L 20 7 M 2 8.5 L 2 18 L 22 18 L 22 8.5 L 12 14.5 Z",
            emailInput);

        HBox resetMsgBox = new HBox(8);
        resetMsgBox.getStyleClass().add("login-error-box");
        resetMsgBox.setAlignment(Pos.CENTER_LEFT);
        resetMsgBox.setVisible(false);
        resetMsgBox.setManaged(false);

        SVGPath rwi = new SVGPath();
        rwi.setContent("M 12 2 L 1 21 H 23 Z M 12 17 A 1.5 1.5 0 1 1 12 14 A 1.5 1.5 0 0 1 12 17 M 11 8 H 13 V 13 H 11 Z");
        rwi.setFill(Color.web("#dc2626"));

        Label resetMsgLabel = new Label();
        resetMsgLabel.getStyleClass().add("login-error-text");
        resetMsgLabel.setWrapText(true);
        resetMsgLabel.setMinWidth(0);
        resetMsgLabel.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(resetMsgLabel, Priority.ALWAYS);
        resetMsgBox.getChildren().addAll(rwi, resetMsgLabel);

        Button cancelBtn = Ui.button("Cancelar", "small-secondary-button");
        cancelBtn.setStyle("-fx-pref-width: 100px; -fx-pref-height: 36px;");
        cancelBtn.setOnAction(e -> root.getChildren().remove(overlay));

        Button sendBtn = Ui.button("Enviar solicitud", "small-primary-button");
        sendBtn.setStyle("-fx-pref-width: 140px; -fx-pref-height: 36px;");

        HBox actions = new HBox(10, Ui.spacer(), cancelBtn, sendBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        dialogCard.getChildren().addAll(title, desc,
                fieldGroup("Correo electrónico", emailInputContainer),
                resetMsgBox, actions);

        overlay.getChildren().add(dialogCard);
        overlay.setAlignment(Pos.CENTER);
        root.getChildren().add(overlay);

        sendBtn.setOnAction(e -> {
            String mail = emailInput.getText() == null ? "" : emailInput.getText().trim();
            if (!mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                resetMsgLabel.setText("Ingresa un correo electrónico válido.");
                resetMsgBox.setVisible(true); resetMsgBox.setManaged(true);
                return;
            }
            sendBtn.setDisable(true); cancelBtn.setDisable(true);
            resetMsgBox.setVisible(false); resetMsgBox.setManaged(false);

            FxTasks.run(() -> com.importease.admin.service.ServiceRegistry.getAuthService().requestPasswordReset(mail), ok -> {
                sendBtn.setDisable(false); cancelBtn.setDisable(false);
                root.getChildren().remove(overlay);
                Ui.info("Solicitud enviada", "Si el correo pertenece a una cuenta administrativa, recibirás instrucciones de recuperación.");
            }, ex -> {
                sendBtn.setDisable(false); cancelBtn.setDisable(false);
                resetMsgLabel.setText(friendly(ex));
                resetMsgBox.setVisible(true); resetMsgBox.setManaged(true);
            });
        });
    }

    /* ════════════════════════════════════════════════════════════════
       ILUSTRACIÓN VECTORIAL (compacta, con clip)
       ════════════════════════════════════════════════════════════════ */

    private Node buildLogoMark() {
        StackPane logo = new StackPane();
        logo.setPrefSize(36, 36);
        logo.setMaxSize(36, 36);
        logo.setMinSize(36, 36);
        logo.setStyle("-fx-background-color: rgba(255,255,255,0.12); -fx-background-radius: 9;");

        SVGPath shield = new SVGPath();
        shield.setContent("M 12 2 L 2 5 V 12 C 2 17 6 21 12 22.5 C 18 21 22 17 22 12 V 5 L 12 2 Z M 10 15 L 6.5 11.5 L 8 10 L 10 12 L 16 6 L 17.5 7.5 Z");
        shield.setFill(Color.WHITE);
        shield.setScaleX(1.2);
        shield.setScaleY(1.2);
        logo.getChildren().add(shield);
        return logo;
    }

    private Node buildVectorIllustration() {
        StackPane container = new StackPane();
        container.getStyleClass().add("login-illustration-card");
        container.setMinSize(0, 0);          // puede encogerse si no hay espacio
        container.setPrefSize(320, 200);
        container.setMaxSize(320, 200);

        // Clip para que el contenido no se desborde
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(container.widthProperty());
        clip.heightProperty().bind(container.heightProperty());
        container.setClip(clip);

        Pane networkPane = new Pane();
        networkPane.setPrefSize(320, 200);
        networkPane.setMinSize(0, 0);

        double cx = 160, cy = 100;

        SVGPath shieldBig = new SVGPath();
        shieldBig.setContent("M 25 2 C 25 2 45 6 45 6 C 45 6 45 35 45 35 C 45 48 25 58 25 58 C 25 58 5 48 5 35 C 5 35 5 6 5 6 Z");
        shieldBig.setFill(Color.web("#2563eb"));
        shieldBig.setStroke(Color.web("#60a5fa"));
        shieldBig.setStrokeWidth(2.5);
        shieldBig.setScaleX(1.6);
        shieldBig.setScaleY(1.6);

        SVGPath check = new SVGPath();
        check.setContent("M 15 28 L 22 35 L 35 18");
        check.setStroke(Color.WHITE);
        check.setStrokeWidth(4);
        check.setStrokeLineCap(StrokeLineCap.ROUND);
        check.setStrokeLineJoin(StrokeLineJoin.ROUND);
        check.setFill(null);
        check.setScaleX(1.3);
        check.setScaleY(1.3);

        StackPane centerIcon = new StackPane(shieldBig, check);
        centerIcon.setLayoutX(cx - 45);
        centerIcon.setLayoutY(cy - 45);
        centerIcon.setPrefSize(90, 90);

        Circle glow1 = new Circle(cx, cy, 55, Color.web("#3b82f6", 0.12));
        Circle glow2 = new Circle(cx, cy, 78, Color.web("#3b82f6", 0.05));

        double[][] nc = {{60,40},{260,40},{60,160},{260,160}};
        for (double[] c : nc) {
            Line line = new Line(cx, cy, c[0], c[1]);
            line.setStroke(Color.web("#93c5fd", 0.35));
            line.setStrokeWidth(1.5);
            line.getStrokeDashArray().addAll(5.0, 5.0);
            networkPane.getChildren().add(line);
        }

        SVGPath s1 = svgNode("M 5 15 L 20 7 L 35 15 L 35 30 L 20 38 L 5 30 Z M 20 7 L 20 38 M 5 15 L 20 23 L 35 15");
        SVGPath s2 = svgNode("M 10 5 H 26 A 2 2 0 0 1 28 7 V 31 A 2 2 0 0 1 26 33 H 10 A 2 2 0 0 1 8 31 V 7 A 2 2 0 0 1 10 5 Z M 14 3 H 22 V 7 H 14 Z M 12 13 H 24 M 12 18 H 24 M 12 23 H 18");
        SVGPath s3 = svgNode("M 5 12 L 20 4 L 35 12 L 35 28 L 20 36 L 5 28 Z M 20 4 L 20 36 M 5 12 L 20 20 L 35 12");
        SVGPath s4 = svgNode("M 20 2 A 18 18 0 1 0 20 38 A 18 18 0 1 0 20 2 Z M 2 20 H 38 M 20 2 A 9 18 0 0 0 20 38 A 9 18 0 0 0 20 2");

        StackPane n1 = nodeWrap(s1, nc[0][0], nc[0][1]);
        StackPane n2 = nodeWrap(s2, nc[1][0], nc[1][1]);
        StackPane n3 = nodeWrap(s3, nc[2][0], nc[2][1]);
        StackPane n4 = nodeWrap(s4, nc[3][0], nc[3][1]);

        networkPane.getChildren().addAll(glow1, glow2, n1, n2, n3, n4, centerIcon);
        container.getChildren().add(networkPane);

        Label ilText = Ui.label("Declaración · Seguridad · Carga", "illustration-text");
        VBox textAndIcon = new VBox(16, container, ilText);
        textAndIcon.setAlignment(Pos.CENTER);
        textAndIcon.setMinHeight(0); // puede encogerse
        return textAndIcon;
    }

    private SVGPath svgNode(String d) {
        SVGPath p = new SVGPath();
        p.setContent(d);
        p.setStroke(Color.web("#93c5fd"));
        p.setStrokeWidth(1.8);
        p.setFill(Color.web("#1e40af", 0.4));
        return p;
    }

    private StackPane nodeWrap(Node svg, double x, double y) {
        StackPane w = new StackPane(svg);
        w.setPrefSize(48, 48);
        w.setMaxSize(48, 48);
        w.getStyleClass().add("illustration-node-wrapper");
        w.setLayoutX(x - 24);
        w.setLayoutY(y - 24);
        return w;
    }

    /* ════════════════════════════════════════════════════════════════
       UTILIDADES DE UI
       ════════════════════════════════════════════════════════════════ */

    private void togglePassword(SVGPath eyeIcon) {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            visiblePasswordField.setText(passwordField.getText());
            visiblePasswordField.setVisible(true); visiblePasswordField.setManaged(true);
            passwordField.setVisible(false); passwordField.setManaged(false);
            eyeIcon.setFill(Color.web("#0f5bff"));
        } else {
            passwordField.setText(visiblePasswordField.getText());
            passwordField.setVisible(true); passwordField.setManaged(true);
            visiblePasswordField.setVisible(false); visiblePasswordField.setManaged(false);
            eyeIcon.setFill(Color.web("#94a3b8"));
        }
    }

    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        loginButton.setText(loading ? "Validando..." : "Ingresar");
        if (loginButton.getGraphic() instanceof SVGPath svg) {
            svg.setFill(loading ? Color.web("#93c5fd") : Color.WHITE);
        }
    }

    private void showInlineError(String msg) {
        errorLabel.setText(msg);
        errorBox.setVisible(true);
        errorBox.setManaged(true);
    }

    private void hideInlineError() {
        errorBox.setVisible(false);
        errorBox.setManaged(false);
    }

    private String messageFor(int status, String body) {
        String be = JsonUtil.value(body, "message");
        if (be == null || be.isBlank()) be = JsonUtil.value(body, "error");
        if (be != null && !be.isBlank()) return be;
        return switch (status) {
            case 400 -> "Completa correctamente los datos y el captcha.";
            case 401 -> "Correo o contraseña incorrectos.";
            case 403 -> "No tienes permisos para acceder al escritorio administrativo.";
            case 429 -> "Demasiados intentos. Tu cuenta está bloqueada temporalmente.";
            case 500 -> "Error interno del servidor.";
            default -> "No se pudo completar la operación. Código HTTP " + status;
        };
    }

    private String friendly(Throwable ex) {
        if (ex instanceof ApiException ae) return ae.getMessage();
        return ex.getMessage() == null
            ? "No se pudo conectar con el servidor administrativo. Verifica que el backend esté activo."
            : ex.getMessage();
    }
}
