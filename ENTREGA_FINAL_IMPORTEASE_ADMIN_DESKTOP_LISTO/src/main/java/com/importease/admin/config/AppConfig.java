package com.importease.admin.config;

import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;
import java.util.prefs.Preferences;

public final class AppConfig {
    private final String apiBaseUrl;
    private final String appMode;
    private final Preferences preferences;

    private AppConfig(String apiBaseUrl, String appMode) {
        this.apiBaseUrl = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
        this.appMode = appMode != null ? appMode.trim().toUpperCase() : "DEV";
        this.preferences = Preferences.userNodeForPackage(AppConfig.class);
    }

    public static AppConfig load() {
        String configured = System.getenv("APP_PUBLIC_URL");
        if (configured == null || configured.isBlank()) {
            configured = System.getProperty("app.apiBaseUrl");
        }
        String mode = System.getenv("APP_MODE");
        if (mode == null || mode.isBlank()) {
            mode = System.getProperty("app.mode");
        }
        Properties props = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                props.load(in);
                if (configured == null || configured.isBlank()) {
                    configured = props.getProperty("api.baseUrl");
                }
                if (mode == null || mode.isBlank()) {
                    mode = props.getProperty("app.mode");
                }
            }
        } catch (Exception ignored) {
            // fallback below
        }
        return new AppConfig(
            Objects.requireNonNullElse(configured, "http://localhost:8082/Importease"),
            Objects.requireNonNullElse(mode, "DEV")
        );
    }

    public String getApiBaseUrl() {
        return apiBaseUrl;
    }

    public String getAppMode() {
        return appMode;
    }

    public String getVersion() {
        return "1.2.0";
    }

    public String getRememberedEmail() {
        return preferences.get("remembered.email", "");
    }

    public void setRememberedEmail(String email) {
        if (email == null || email.isBlank()) {
            preferences.remove("remembered.email");
        } else {
            preferences.put("remembered.email", email.trim());
        }
    }
}
