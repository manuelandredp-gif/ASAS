package com.importease.admin.ui;

import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.ui.modules.AdminModuleView;
import com.importease.admin.ui.modules.DashboardView;
import com.importease.admin.ui.modules.ModuleFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MainShell {
    private final AppConfig config;
    private final AuthSession session;
    private final Runnable onLogout;
    private final BorderPane root;
    private final VBox nav;
    private final StackPane content;
    private final Label title;
    private final Map<String, Button> buttons = new LinkedHashMap<>();

    public MainShell(AppConfig config, AuthSession session, Runnable onLogout) {
        this.config = config;
        this.session = session;
        this.onLogout = onLogout;
        this.root = new BorderPane();
        this.nav = new VBox(4);
        this.content = new StackPane();
        this.title = Ui.label("Dashboard Operativo", "topbar-title");
        build();
        showDashboard();
    }

    public Parent getRoot() { return root; }

    private void build() {
        root.getStyleClass().add("shell-root");
        javafx.scene.control.ScrollPane sidebarScroll = new javafx.scene.control.ScrollPane(buildSidebar());
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sidebarScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        root.setLeft(sidebarScroll);
        root.setTop(buildTopbar());
        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 0;");
        root.setCenter(scroll);
    }

    private Parent buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(220);
        sidebar.setPadding(new Insets(20, 14, 16, 14));

        // Brand
        SVGPath shield = new SVGPath();
        shield.setContent("M 12 2 L 2 5 V 12 C 2 17 6 21 12 22.5 C 18 21 22 17 22 12 V 5 L 12 2 Z M 10 15 L 6.5 11.5 L 8 10 L 10 12 L 16 6 L 17.5 7.5 Z");
        shield.setFill(Color.WHITE);
        StackPane logoWrap = new StackPane(shield);
        logoWrap.setPrefSize(38, 38);
        logoWrap.setMaxSize(38, 38);
        logoWrap.setStyle("-fx-background-color: #2563eb; -fx-background-radius: 10;");

        Label brandName = new Label("ImportEase");
        brandName.getStyleClass().add("sidebar-brand");
        Label brandSub = new Label("Admin");
        brandSub.getStyleClass().add("sidebar-subtitle");
        VBox brandText = new VBox(0, brandName, brandSub);
        HBox brand = new HBox(10, logoWrap, brandText);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 0, 12, 0));

        // Navigation
        nav.getStyleClass().add("sidebar-nav");
        addNav("Dashboard", "M 3 13 H 11 V 3 H 3 V 13 Z M 3 21 H 11 V 15 H 3 V 21 Z M 13 21 H 21 V 11 H 13 V 21 Z M 13 3 V 9 H 21 V 3 H 13 Z", "DASHBOARD:VIEW", this::showDashboard);
        addNav("Usuarios", "M 16 11 C 17.66 11 18.99 9.66 18.99 8 C 18.99 6.34 17.66 5 16 5 C 14.34 5 13 6.34 13 8 C 13 9.66 14.34 11 16 11 Z M 8 11 C 9.66 11 10.99 9.66 10.99 8 C 10.99 6.34 9.66 5 8 5 C 6.34 5 5 6.34 5 8 C 5 9.66 6.34 11 8 11 Z M 8 13 C 5.67 13 1 14.17 1 16.5 V 19 H 15 V 16.5 C 15 14.17 10.33 13 8 13 Z M 16 13 C 15.71 13 15.38 13.02 15.03 13.05 C 16.19 13.89 17 15.02 17 16.5 V 19 H 23 V 16.5 C 23 14.17 18.33 13 16 13 Z", "USERS:VIEW", () -> showModule(ModuleFactory.users(session)));
        addNav("Roles y Permisos", "M 12 2 C 8.13 2 5 5.13 5 9 C 5 11.57 6.39 13.81 8.47 15.03 L 8.47 22 L 12 20 L 15.53 22 L 15.53 15.03 C 17.61 13.81 19 11.57 19 9 C 19 5.13 15.87 2 12 2 Z M 12 13 C 9.79 13 8 11.21 8 9 C 8 6.79 9.79 5 12 5 C 14.21 5 16 6.79 16 9 C 16 11.21 14.21 13 12 13 Z", "ROLES:VIEW", () -> showModule(ModuleFactory.roles(session)));
        addNav("Importaciones", "M 20 6 H 12 L 10 4 H 4 C 2.9 4 2 4.9 2 6 V 18 C 2 19.1 2.9 20 4 20 H 20 C 21.1 20 22 19.1 22 18 V 8 C 22 6.9 21.1 6 20 6 Z M 20 18 H 4 V 8 H 20 V 18 Z", "EXPEDIENTS:VIEW", () -> showModule(ModuleFactory.expedients(session)));
        addNav("Documentos", "M 14 2 H 6 C 4.9 2 4 2.9 4 4 V 20 C 4 21.1 4.89 22 5.99 22 H 18 C 19.1 22 20 21.1 20 20 V 8 L 14 2 Z M 16 18 H 8 V 16 H 16 V 18 Z M 16 14 H 8 V 12 H 16 V 14 Z M 13 9 V 3.5 L 18.5 9 H 13 Z", "DOCUMENTS:VIEW", () -> showModule(ModuleFactory.documents(session)));
        addNav("Restricciones", "M 12 1 L 3 5 V 11 C 3 16.55 6.84 21.74 12 23 C 17.16 21.74 21 16.55 21 11 V 5 L 12 1 Z M 12 11.99 H 19 C 18.47 16.11 15.72 19.78 12 20.93 V 12 H 5 V 6.3 L 12 3.19 V 11.99 Z", "RESTRICTIONS:VIEW", () -> showModule(ModuleFactory.restrictions(session)));
        addNav("Entidades", "M 12 2 L 2 7 V 9 H 22 V 7 L 12 2 Z M 4 11 V 20 H 7 V 11 H 4 Z M 10 11 V 20 H 14 V 11 H -10 Z M 17 11 V 20 H 20 V 11 H -17 Z", "ENTITIES:VIEW", () -> showModule(ModuleFactory.entities(session)));
        addNav("Fuentes", "M 3.9 12 C 3.9 10.29 5.29 8.9 7 8.9 H 11 V 7 H 7 C 4.24 7 2 9.24 2 12 C 2 14.76 4.24 17 7 17 H 11 V 15.1 H 7 C 5.29 15.1 3.9 13.71 3.9 12 Z M 8 13 H 16 V 11 H 8 V 13 Z M 17 7 H 13 V 8.9 H 17 C 18.71 8.9 20.1 10.29 20.1 12 C 20.1 13.71 18.71 15.1 17 15.1 H 13 V 17 H 17 C 19.76 17 22 14.76 22 12 C 22 9.24 19.76 7 17 7 Z", "SOURCES:VIEW", () -> showModule(ModuleFactory.sources(session)));
        addNav("Catálogos", "M 4 6 H 2 V 20 C 2 21.1 2.9 22 4 22 H 18 V 20 H 4 V 6 Z M 20 2 H 8 C 6.9 2 6 2.9 6 4 V 16 C 6 17.1 6.9 18 8 18 H 20 C 21.1 18 22 17.1 22 16 V 4 C 22 2.9 21.1 2 20 2 Z M 20 16 H 8 V 4 H 20 V 16 Z M 10 9 H 18 V 11 H 10 V 9 Z M 10 12 H 14 V 14 H 10 V 12 Z M 10 6 H 18 V 8 H 10 V 6 Z", "CATALOGS:VIEW", () -> showModule(ModuleFactory.catalogs(session)));
        addNav("Contenido Web", "M 3 17.25 V 21 H 6.75 L 17.81 9.94 L 14.06 6.19 L 3 17.25 Z M 20.71 7.04 C 21.1 6.65 21.1 6.02 20.71 5.63 L 18.37 3.29 C 17.98 2.9 17.35 2.9 16.96 3.29 L 15.13 5.12 L 18.88 8.87 L 20.71 7.04 Z", "CONTENT:VIEW", () -> showModule(ModuleFactory.content(session)));
        addNav("Auditoría", "M 19 3 H 14.82 C 14.4 1.84 13.3 1 12 1 C 10.7 1 9.6 1.84 9.18 3 H 5 C 3.9 3 3 3.9 3 5 V 21 C 3 22.1 3.9 23 5 23 H 19 C 20.1 23 21 22.1 21 21 V 5 C 21 3.9 20.1 3 19 3 Z M 12 3 C 12.55 3 13 3.45 13 4 C 13 4.55 12.55 5 12 5 C 11.45 5 11 4.55 11 4 C 11 3.45 11.45 3 12 3 Z M 14 19 H 7 V 17 H 14 V 19 Z M 17 15 H 7 V 13 H 17 V 15 Z M 17 11 H 7 V 9 H 17 V 11 Z", "AUDIT:VIEW", () -> showModule(ModuleFactory.audit(session)));
        addNav("Reportes", "M 19 3 H 5 C 3.9 3 3 3.9 3 5 V 19 C 3 20.1 3.9 21 5 21 H 19 C 20.1 21 21 20.1 21 19 V 5 C 21 3.9 20.1 3 19 3 Z M 9 17 H 7 V 10 H 9 V 17 Z M 13 17 H 11 V 7 H 13 V 17 Z M 17 17 H 15 V 13 H 17 V 17 Z", "REPORTS:VIEW", () -> showModule(ModuleFactory.reports(session)));
        addNav("Configuración", "M 19.14 12.94 C 19.18 12.64 19.2 12.33 19.2 12 C 19.2 11.68 19.18 11.36 19.13 11.06 L 21.16 9.48 C 21.34 9.34 21.39 9.07 21.28 8.87 L 19.36 5.55 C 19.24 5.33 18.99 5.26 18.77 5.33 L 16.38 6.29 C 15.88 5.91 15.35 5.59 14.76 5.35 L 14.4 2.81 C 14.36 2.57 14.16 2.4 13.92 2.4 H 10.08 C 9.84 2.4 9.65 2.57 9.61 2.81 L 9.25 5.35 C 8.66 5.59 8.12 5.92 7.63 6.29 L 5.24 5.33 C 5.02 5.25 4.77 5.33 4.65 5.55 L 2.74 8.87 C 2.62 9.08 2.66 9.34 2.86 9.48 L 4.89 11.06 C 4.84 11.36 4.8 11.69 4.8 12 C 4.8 12.31 4.82 12.64 4.87 12.94 L 2.84 14.52 C 2.66 14.66 2.61 14.93 2.72 15.13 L 4.64 18.45 C 4.76 18.67 5.01 18.74 5.23 18.67 L 7.62 17.71 C 8.12 18.09 8.65 18.41 9.24 18.65 L 9.6 21.19 C 9.65 21.43 9.84 21.6 10.08 21.6 H 13.92 C 14.16 21.6 14.36 21.43 14.39 21.19 L 14.75 18.65 C 15.34 18.41 15.88 18.09 16.37 17.71 L 18.76 18.67 C 18.98 18.75 19.23 18.67 19.35 18.45 L 21.27 15.13 C 21.39 14.91 21.34 14.66 21.15 14.52 L 19.14 12.94 Z M 12 15.6 C 10.02 15.6 8.4 13.98 8.4 12 C 8.4 10.02 10.02 8.4 12 8.4 C 13.98 8.4 15.6 10.02 15.6 12 C 15.6 13.98 13.98 15.6 12 15.6 Z", "CONFIG:VIEW", () -> showModule(ModuleFactory.config(session, config)));
        addNav("Cerrar sesión", "M 10.09 15.59 L 11.5 17 L 16.5 12 L 11.5 7 L 10.09 8.41 L 12.67 11 H 3 V 13 H 12.67 Z M 19 3 H 5 C 3.89 3 3 3.9 3 5 V 9 H 5 V 5 H 19 V 19 H 5 V 15 H 3 V 19 C 3 20.1 3.89 21 5 21 H 19 C 20.1 21 21 20.1 21 19 V 5 C 21 3.9 20.1 3 19 3 Z", "DASHBOARD:VIEW", this::logout);

        // Spacer
        Region spacer = Ui.spacer();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Collapse link
        Label collapseLink = new Label("\u00AB Contraer men\u00FA");
        collapseLink.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11.5px; -fx-cursor: hand;");
        collapseLink.setPadding(new Insets(6, 0, 6, 8));

        // Footer
        Separator footerSep = new Separator();
        Label version = new Label("Versi\u00F3n 1.2.0");
        version.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 10.5px;");
        Circle onlineDot = new Circle(4, Color.web("#22c55e"));
        Label onlineLabel = new Label("En l\u00EDnea");
        onlineLabel.setStyle("-fx-text-fill: #22c55e; -fx-font-size: 10.5px;");
        HBox footerRow = new HBox(8, version, onlineDot, onlineLabel);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        footerRow.setPadding(new Insets(6, 0, 0, 0));

        sidebar.getChildren().addAll(brand, new Separator(), nav, spacer, collapseLink, footerSep, footerRow);
        return sidebar;
    }

    private void addNav(String text, String svgPath, String permission, Runnable action) {
        if (!session.can(permission)) return;
        Button b = new Button();
        b.getStyleClass().add("sidebar-button");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setCursor(javafx.scene.Cursor.HAND);

        SVGPath icon = new SVGPath();
        icon.setContent(svgPath);
        icon.setFill(Color.web("#64748b"));
        icon.setScaleX(0.75);
        icon.setScaleY(0.75);

        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 600;");

        HBox graphic = new HBox(10, icon, lbl);
        graphic.setAlignment(Pos.CENTER_LEFT);
        b.setGraphic(graphic);
        b.setText(null);

        b.setOnAction(e -> { select(text); action.run(); });

        b.setOnMouseEntered(e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(150), b);
            st.setToX(1.02);
            st.setToY(1.02);
            st.play();
        });
        b.setOnMouseExited(e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(150), b);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        nav.getChildren().add(b);
        buttons.put(text, b);
    }

    private Parent buildTopbar() {
        HBox topbar = new HBox(14);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);
        topbar.setPadding(new Insets(12, 24, 12, 24));

        // Hamburger menu
        Label hamburger = new Label("\u2630");
        hamburger.setStyle("-fx-font-size: 18px; -fx-text-fill: #475569; -fx-cursor: hand;");

        // Title
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: 800; -fx-text-fill: #0f172a;");

        Region spacerLeft = Ui.spacer();

        // Search bar
        TextField searchBar = new TextField();
        searchBar.setPromptText("Buscar en todo el sistema...");
        searchBar.getStyleClass().add("topbar-search");
        searchBar.setPrefWidth(280);
        searchBar.setPrefHeight(38);
        searchBar.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px; -fx-prompt-text-fill: #94a3b8; -fx-padding: 0 12;");

        // Keyboard shortcut badge
        Label shortcut = new Label("\u2318 K");
        shortcut.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #e2e8f0; -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #94a3b8; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 6;");

        HBox searchBox = new HBox(6, searchBar, shortcut);
        searchBox.setAlignment(Pos.CENTER);

        Region spacerRight = Ui.spacer();

        // Notification bell
        StackPane bellWrap = new StackPane();
        SVGPath bell = new SVGPath();
        bell.setContent("M 12 22 C 13.1 22 14 21.1 14 20 H 10 C 10 21.1 10.9 22 12 22 Z M 18 16 V 11 C 18 7.93 16.37 5.36 13.5 4.68 V 4 C 13.5 3.17 12.83 2.5 12 2.5 C 11.17 2.5 10.5 3.17 10.5 4 V 4.68 C 7.64 5.36 6 7.92 6 11 V 16 L 4 18 V 19 H 20 V 18 L 18 16 Z");
        bell.setFill(Color.web("#64748b"));
        bell.setScaleX(0.85);
        bell.setScaleY(0.85);
        Label bellBadge = new Label("5");
        bellBadge.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 8px; -fx-font-weight: bold; -fx-background-radius: 50; -fx-padding: 1 4; -fx-translate-x: 8; -fx-translate-y: -8;");
        bellWrap.getChildren().addAll(bell, bellBadge);
        bellWrap.setMaxSize(32, 32);

        // Profile avatar
        String initials = session.initials();
        Label avatarLabel = new Label(initials);
        avatarLabel.getStyleClass().add("avatar-circle-text");
        StackPane avatar = new StackPane(avatarLabel);
        avatar.getStyleClass().addAll("avatar-circle-wrap", "av-blue");
        avatar.setPrefSize(36, 36);
        avatar.setMaxSize(36, 36);

        // Name + email
        Label nameLabel = new Label(session.getDisplayName() != null ? session.getDisplayName() : "Administrador");
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: #0f172a;");
        Label emailLabel = new Label(session.getEmail() != null ? session.getEmail() : "admin@importease.mx");
        emailLabel.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #64748b;");
        VBox profileText = new VBox(0, nameLabel, emailLabel);

        Label chevron = new Label("\u02C5");
        chevron.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px;");

        topbar.getChildren().addAll(hamburger, title, spacerLeft, searchBox, spacerRight, bellWrap, avatar, profileText, chevron);
        return topbar;
    }

    private void logout() {
        try { com.importease.admin.service.ServiceRegistry.getAuthService().logout(); } catch (Exception ignored) { }
        onLogout.run();
    }

    private void showDashboard() {
        select("Dashboard");
        title.setText("Dashboard Operativo");
        Parent root = new DashboardView(session, this::navigateToModule).getRoot();
        content.getChildren().setAll(root);

        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    public void navigateToModule(String moduleName) {
        Button b = buttons.get(moduleName);
        if (b != null) {
            b.fire();
        }
    }

    private void showModule(AdminModuleView module) {
        title.setText(module.title());
        Parent root = module.getRoot();
        content.getChildren().setAll(root);
        module.refresh();

        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private void select(String key) {
        buttons.forEach((k, b) -> {
            b.getStyleClass().remove("sidebar-button-active");
            // Reset icon color
            if (b.getGraphic() instanceof HBox hbox) {
                if (!hbox.getChildren().isEmpty() && hbox.getChildren().get(0) instanceof SVGPath svg) {
                    svg.setFill(Color.web("#64748b"));
                }
                if (hbox.getChildren().size() > 1 && hbox.getChildren().get(1) instanceof Label lbl) {
                    lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #475569;");
                }
            }
        });
        Button active = buttons.get(key);
        if (active != null) {
            if (!active.getStyleClass().contains("sidebar-button-active")) {
                active.getStyleClass().add("sidebar-button-active");
            }
            // Set active icon color to blue
            if (active.getGraphic() instanceof HBox hbox) {
                if (!hbox.getChildren().isEmpty() && hbox.getChildren().get(0) instanceof SVGPath svg) {
                    svg.setFill(Color.web("#2563eb"));
                }
                if (hbox.getChildren().size() > 1 && hbox.getChildren().get(1) instanceof Label lbl) {
                    lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #2563eb;");
                }
            }
        }
    }
}
