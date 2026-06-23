package com.importease.admin;

import com.importease.admin.config.AppConfig;
import com.importease.admin.security.AuthSession;
import com.importease.admin.service.ServiceRegistry;
import com.importease.admin.ui.LoginView;
import com.importease.admin.ui.MainShell;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class App extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        AppConfig config = AppConfig.load();
        ServiceRegistry.initialize(config);
        showLogin(config);
    }

    public static void showLogin(AppConfig config) {
        LoginView view = new LoginView(config, session -> showMain(config, session));
        // Use screen-aware dimensions to prevent the scene from being
        // larger than the actual screen (which causes StackPane centering offsets)
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double w = Math.min(1440, screenBounds.getWidth() * 0.92);
        double h = Math.min(900, screenBounds.getHeight() * 0.88);
        Scene scene = new Scene(view.getRoot(), w, h);
        scene.getStylesheets().add(App.class.getResource("/application.css").toExternalForm());
        primaryStage.setTitle("ImportEase Admin Desktop - Iniciar Sesión");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
        
        primaryStage.setX(screenBounds.getMinX());
        primaryStage.setY(screenBounds.getMinY());
        primaryStage.setWidth(screenBounds.getWidth());
        primaryStage.setHeight(screenBounds.getHeight());
        
        primaryStage.show();
    }

    public static void showMain(AppConfig config, AuthSession session) {
        MainShell shell = new MainShell(config, session, () -> showLogin(config));
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double w = Math.min(1440, screenBounds.getWidth() * 0.92);
        double h = Math.min(900, screenBounds.getHeight() * 0.88);
        Scene scene = new Scene(shell.getRoot(), w, h);
        scene.getStylesheets().add(App.class.getResource("/application.css").toExternalForm());
        primaryStage.setTitle("ImportEase Admin Desktop");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);

        primaryStage.setX(screenBounds.getMinX());
        primaryStage.setY(screenBounds.getMinY());
        primaryStage.setWidth(screenBounds.getWidth());
        primaryStage.setHeight(screenBounds.getHeight());

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
