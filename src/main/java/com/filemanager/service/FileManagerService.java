package com.filemanager.service;

import com.filemanager.model.FileTableModel;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FileManagerService {

    public List<FileTableModel> listDirectory(Path directory) throws IOException {
        validateDirectory(directory);

        List<FileTableModel> result = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
            for (Path path : stream) {
                result.add(new FileTableModel(path));
            }
        }

        result.sort(Comparator
                .comparing(FileTableModel::isDirectory).reversed()
                .thenComparing(item -> item.getName().toLowerCase()));
        return result;
    }

    public Path createFile(Path directory, String fileName) throws IOException {
        validateDirectory(directory);
        validateName(fileName);
        return Files.createFile(directory.resolve(fileName));
    }

    public Path createDirectory(Path directory, String directoryName) throws IOException {
        validateDirectory(directory);
        validateName(directoryName);
        return Files.createDirectory(directory.resolve(directoryName));
    }

    public void delete(Path path) throws IOException {
        validateSource(path);

        if (Files.isDirectory(path)) {
            deleteDirectory(path);
        } else {
            Files.delete(path);
        }
    }

    public Path copy(Path source, Path targetDirectory) throws IOException {
        validateSource(source);
        validateDirectory(targetDirectory);

        Path target = uniqueTarget(targetDirectory.resolve(source.getFileName()));
        if (Files.isDirectory(source)) {
            copyDirectory(source, target);
        } else {
            Files.copy(source, target, StandardCopyOption.COPY_ATTRIBUTES);
        }

        return target;
    }

    public Path move(Path source, Path targetDirectory) throws IOException {
        validateSource(source);
        validateDirectory(targetDirectory);
        return Files.move(source, uniqueTarget(targetDirectory.resolve(source.getFileName())));
    }

    public Path rename(Path source, String newName) throws IOException {
        validateSource(source);
        validateName(newName);

        Path parent = source.getParent();
        if (parent == null) {
            throw new IOException("Нельзя переименовать корневой объект.");
        }

        Path target = parent.resolve(newName);
        if (Files.exists(target)) {
            throw new FileAlreadyExistsException(target.toString());
        }

        return Files.move(source, target);
    }

    public void open(Path path) throws IOException {
        validateSource(path);

        if (!Desktop.isDesktopSupported()) {
            throw new IOException("Открытие файлов не поддерживается текущей системой.");
        }

        Desktop.getDesktop().open(path.toFile());
    }

    private void copyDirectory(Path source, Path target) throws IOException {
        try (var stream = Files.walk(source)) {
            for (Path current : stream.toList()) {
                Path relative = source.relativize(current);
                Path destination = target.resolve(relative);

                if (Files.isDirectory(current)) {
                    Files.createDirectories(destination);
                } else {
                    Files.copy(current, destination, StandardCopyOption.COPY_ATTRIBUTES);
                }
            }
        }
    }

    private void deleteDirectory(Path directory) throws IOException {
        try (var stream = Files.walk(directory)) {
            List<Path> paths = stream.sorted(Comparator.reverseOrder()).toList();
            for (Path path : paths) {
                Files.delete(path);
            }
        }
    }

    private Path uniqueTarget(Path target) throws IOException {
        if (!Files.exists(target)) {
            return target;
        }

        String fileName = target.getFileName().toString();
        String baseName = fileName;
        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex > 0) {
            baseName = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }

        Path parent = target.getParent();
        for (int index = 1; index < 1000; index++) {
            Path candidate = parent.resolve(baseName + " - копия " + index + extension);
            if (!Files.exists(candidate)) {
                return candidate;
            }
        }

        throw new IOException("Не удалось подобрать свободное имя.");
    }

    private void validateDirectory(Path directory) throws IOException {
        if (directory == null || !Files.isDirectory(directory)) {
            throw new IOException("Директория недоступна.");
        }
    }

    private void validateSource(Path source) throws IOException {
        if (source == null || !Files.exists(source)) {
            throw new IOException("Файл или папка не найдены.");
        }
    }

    private void validateName(String name) throws IOException {
        if (name == null || name.isBlank()) {
            throw new IOException("Имя не может быть пустым.");
        }

        if (name.contains("/") || name.contains("\\") || name.contains(":")) {
            throw new IOException("Имя содержит недопустимые символы.");
        }
    }
}
