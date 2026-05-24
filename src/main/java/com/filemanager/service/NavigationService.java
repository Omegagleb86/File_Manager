package com.filemanager.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;

public class NavigationService {

    private final Deque<Path> backHistory = new ArrayDeque<>();
    private final Deque<Path> forwardHistory = new ArrayDeque<>();
    private Path currentDirectory;

    public NavigationService(Path startDirectory) {
        if (startDirectory != null && Files.isDirectory(startDirectory)) {
            currentDirectory = startDirectory;
        } else {
            currentDirectory = Path.of(System.getProperty("user.home"));
        }
    }

    public Path getCurrentDirectory() {
        return currentDirectory;
    }

    public void changeDirectory(Path directory) {
        if (directory == null || !Files.isDirectory(directory)) {
            return;
        }

        if (!directory.equals(currentDirectory)) {
            backHistory.push(currentDirectory);
            forwardHistory.clear();
            currentDirectory = directory;
        }
    }

    public Path goBack() {
        if (!backHistory.isEmpty()) {
            forwardHistory.push(currentDirectory);
            currentDirectory = backHistory.pop();
        }

        return currentDirectory;
    }

    public Path goForward() {
        if (!forwardHistory.isEmpty()) {
            backHistory.push(currentDirectory);
            currentDirectory = forwardHistory.pop();
        }

        return currentDirectory;
    }

    public Path goHome() {
        changeDirectory(Path.of(System.getProperty("user.home")));
        return currentDirectory;
    }

    public boolean canGoBack() {
        return !backHistory.isEmpty();
    }

    public boolean canGoForward() {
        return !forwardHistory.isEmpty();
    }
}
