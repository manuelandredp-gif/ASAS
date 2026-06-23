package com.importease.admin.ui.modules;

import javafx.scene.Parent;

public interface AdminModuleView {
    String title();
    Parent getRoot();
    void refresh();
}
