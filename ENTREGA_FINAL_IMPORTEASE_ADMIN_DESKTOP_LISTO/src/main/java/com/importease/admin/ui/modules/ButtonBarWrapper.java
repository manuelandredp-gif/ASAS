package com.importease.admin.ui.modules;

import com.importease.admin.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

final class ButtonBarWrapper {
    private ButtonBarWrapper() {}

    static void add(VBox root, String text, boolean enabled, Runnable action) {
        HBox bar;
        if (!root.getChildren().isEmpty() && root.getChildren().get(root.getChildren().size() - 1) instanceof HBox h && h.getStyleClass().contains("module-action-bar")) {
            bar = h;
        } else {
            bar = new HBox(10);
            bar.setAlignment(Pos.CENTER_LEFT);
            bar.getStyleClass().add("module-action-bar");
            root.getChildren().add(bar);
        }
        Button b = Ui.button(text, enabled ? "toolbar-button" : "toolbar-button-disabled");
        b.setDisable(!enabled);
        b.setOnAction(e -> action.run());
        bar.getChildren().add(b);
    }
}
