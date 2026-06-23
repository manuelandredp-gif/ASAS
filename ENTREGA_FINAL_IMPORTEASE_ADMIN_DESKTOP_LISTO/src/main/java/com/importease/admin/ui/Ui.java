package com.importease.admin.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Base64;
import java.util.Optional;

public final class Ui {
    private Ui() {}

    public static Label label(String text, String styleClass) {
        Label label = new Label(text);
        if (styleClass != null && !styleClass.isBlank()) label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        return label;
    }

    public static Button button(String text, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setCursor(javafx.scene.Cursor.HAND);
        return button;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(14, children);
        box.getStyleClass().add("admin-card");
        return box;
    }

    public static HBox metric(String icon, String title, String value, String hint, String accentClass) {
        Label badge = new Label(icon);
        badge.getStyleClass().addAll("metric-icon", accentClass);
        Label t = label(title, "metric-title");
        Label v = label(value, "metric-value");
        Label h = label(hint, "metric-hint");
        VBox texts = new VBox(3, t, v, h);
        HBox box = new HBox(14, badge, texts);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().add("metric-card");
        HBox.setHgrow(texts, Priority.ALWAYS);
        return box;
    }

    public static TextField input(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("admin-input");
        field.setPrefHeight(42);
        return field;
    }

    public static TextArea area(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.getStyleClass().add("admin-area");
        area.setPrefRowCount(4);
        area.setWrapText(true);
        return area;
    }

    public static Label badge(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("badge", styleClass);
        return label;
    }

    public static void info(String title, String message) { alert(Alert.AlertType.INFORMATION, title, message); }
    public static void error(String title, String message) { alert(Alert.AlertType.ERROR, title, message); }
    public static void warn(String title, String message) { alert(Alert.AlertType.WARNING, title, message); }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private static void alert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static Optional<String> prompt(String title, String header, String defaultText) {
        TextInputDialog dialog = new TextInputDialog(defaultText == null ? "" : defaultText);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        return dialog.showAndWait();
    }

    public static File chooseSave(Window window, String title, String name) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(name);
        return chooser.showSaveDialog(window);
    }

    public static ImageView imageFromBase64(String base64, double fitWidth, double fitHeight) {
        String clean = base64 == null ? "" : base64;
        int comma = clean.indexOf(',');
        if (comma >= 0) clean = clean.substring(comma + 1);
        byte[] bytes = Base64.getDecoder().decode(clean);
        ImageView view = new ImageView(new Image(new ByteArrayInputStream(bytes)));
        view.setPreserveRatio(true);
        view.setFitWidth(fitWidth);
        view.setFitHeight(fitHeight);
        return view;
    }

    public static Region spacer() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); VBox.setVgrow(r, Priority.ALWAYS); return r; }

    public static Node logoMark() {
        StackPane logo = new StackPane();
        Rectangle rect = new Rectangle(28, 28);
        rect.setArcWidth(8);
        rect.setArcHeight(8);
        rect.setFill(Color.web("#2563eb"));
        Label icon = new Label("◆");
        icon.setTextFill(Color.WHITE);
        icon.setFont(Font.font("System", FontWeight.BOLD, 13));
        logo.getChildren().addAll(rect, icon);
        return logo;
    }
}
