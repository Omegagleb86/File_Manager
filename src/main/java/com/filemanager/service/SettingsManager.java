package com.filemanager.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SettingsManager {

    private static final String LAST_DIRECTORY = "lastDirectory";
    private static final String THEME_COLOR = "themeColor";
    private final Path settingsPath = Path.of(System.getProperty("user.home"), ".file-manager.properties");
    private final Properties properties = new Properties();

    public SettingsManager() {
        load();
    }

    public Path getLastDirectory() {
        String value = properties.getProperty(LAST_DIRECTORY);
        if (value == null || value.isBlank()) {
            return Path.of(System.getProperty("user.home"));
        }

        Path path = Path.of(value);
        return Files.isDirectory(path) ? path : Path.of(System.getProperty("user.home"));
    }

    public void setLastDirectory(Path directory) {
        if (directory != null) {
            properties.setProperty(LAST_DIRECTORY, directory.toString());
        }
    }

    public String getThemeColor() {
        return properties.getProperty(THEME_COLOR, "Серый");
    }

    public void setThemeColor(String themeColor) {
        if (themeColor != null && !themeColor.isBlank()) {
            properties.setProperty(THEME_COLOR, themeColor);
        }
    }

    public void save() {
        try (OutputStream output = Files.newOutputStream(settingsPath)) {
            properties.store(output, "File Manager settings");
        } catch (IOException ignored) {
            // Settings are not critical for the main file manager workflow.
        }
    }

    private void load() {
        if (!Files.exists(settingsPath)) {
            return;
        }

        try (InputStream input = Files.newInputStream(settingsPath)) {
            properties.load(input);
        } catch (IOException ignored) {
            properties.clear();
        }
    }
}
