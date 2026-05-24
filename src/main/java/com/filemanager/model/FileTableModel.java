package com.filemanager.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class FileTableModel {

    private final ObjectProperty<Path> path;
    private final StringProperty name;
    private final StringProperty type;
    private final LongProperty size;
    private final ObjectProperty<LocalDateTime> modifiedAt;
    private final BooleanProperty directory;

    public FileTableModel(Path path) {
        this.path = new SimpleObjectProperty<>(path);
        this.name = new SimpleStringProperty(resolveName(path));
        this.directory = new SimpleBooleanProperty(Files.isDirectory(path));
        this.type = new SimpleStringProperty(resolveType(path, isDirectory()));
        this.size = new SimpleLongProperty(resolveSize(path, isDirectory()));
        this.modifiedAt = new SimpleObjectProperty<>(resolveModifiedAt(path));
    }

    private String resolveName(Path path) {
        Path fileName = path.getFileName();
        return fileName == null ? path.toString() : fileName.toString();
    }

    private String resolveType(Path path, boolean directory) {
        if (directory) {
            return "Папка";
        }

        String fileName = resolveName(path);
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex >= 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1).toUpperCase();
        }

        return "Файл";
    }

    private long resolveSize(Path path, boolean directory) {
        if (directory) {
            return 0L;
        }

        try {
            return Files.size(path);
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private LocalDateTime resolveModifiedAt(Path path) {
        try {
            return LocalDateTime.ofInstant(Files.getLastModifiedTime(path).toInstant(), ZoneId.systemDefault());
        } catch (Exception ignored) {
            return LocalDateTime.MIN;
        }
    }

    public Path getPath() {
        return path.get();
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getType() {
        return type.get();
    }

    public StringProperty typeProperty() {
        return type;
    }

    public long getSize() {
        return size.get();
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt.get();
    }

    public boolean isDirectory() {
        return directory.get();
    }
}
