
package com.jobtrack.util;

import com.jobtrack.config.AppConfig;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.net.URL;
import java.util.prefs.Preferences;

public final class ThemeManager {

    private static final Preferences PREFERENCES =
            Preferences.userNodeForPackage(ThemeManager.class);

    private static final String THEME_KEY = "application_theme";

    private ThemeManager() {
    }

    public static String getCurrentTheme() {
        return PREFERENCES.get(
                THEME_KEY,
                AppConfig.DARK_THEME
        );
    }

    public static void setTheme(String theme) {

        if (!theme.equals(AppConfig.DARK_THEME)
                && !theme.equals(AppConfig.LIGHT_THEME)) {
            throw new IllegalArgumentException("Invalid theme: " + theme);
        }

        PREFERENCES.put(THEME_KEY, theme);
    }

    public static boolean isDarkMode() {
        return getCurrentTheme().equals(AppConfig.DARK_THEME);
    }

    public static void applyTheme(Scene scene) {

        scene.getStylesheets().setAll(stylesheetUrl());
    }

    public static void applyTheme(DialogPane dialogPane) {
        dialogPane.getStylesheets().setAll(stylesheetUrl());
    }

    private static String stylesheetUrl() {
        String theme = getCurrentTheme();

        String stylesheet = theme.equals(AppConfig.LIGHT_THEME)
                ? "/css/light-theme.css"
                : "/css/dark-theme.css";

        URL resource = ThemeManager.class.getResource(stylesheet);

        if (resource == null) {
            throw new IllegalStateException(
                    "Theme stylesheet not found: " + stylesheet
            );
        }

        return resource.toExternalForm();
    }

    public static void toggleTheme(Scene scene) {

        String newTheme = isDarkMode()
                ? AppConfig.LIGHT_THEME
                : AppConfig.DARK_THEME;

        setTheme(newTheme);

        applyTheme(scene);
    }
}
