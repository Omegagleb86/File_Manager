package com.filemanager.controller;

import com.filemanager.model.FileTableModel;
import com.filemanager.service.FileManagerService;
import com.filemanager.service.NavigationService;
import com.filemanager.service.SearchService;
import com.filemanager.service.SettingsManager;
import com.filemanager.util.DialogManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.DirectoryChooser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainController {

    private final FileManagerService fileManagerService = new FileManagerService();
    private final SearchService searchService = new SearchService();
    private final SettingsManager settingsManager = new SettingsManager();
    private final DialogManager dialogManager = new DialogManager();
    private final ObservableList<FileTableModel> visibleItems = FXCollections.observableArrayList();

    private NavigationService navigationService;
    private List<FileTableModel> directoryItems = List.of();

    @FXML
    private Button backButton;

    @FXML
    private Button forwardButton;

    @FXML
    private TextField pathField;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<FileTableModel> fileTable;

    @FXML
    private TableColumn<FileTableModel, String> nameColumn;

    @FXML
    private TableColumn<FileTableModel, String> typeColumn;

    @FXML
    private TableColumn<FileTableModel, String> sizeColumn;

    @FXML
    private TableColumn<FileTableModel, String> modifiedColumn;

    @FXML
    private TableColumn<FileTableModel, String> pathColumn;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        navigationService = new NavigationService(settingsManager.getLastDirectory());
        configureTable();
        configureEvents();
        refreshDirectory();
    }

    private void configureTable() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        typeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        sizeColumn.setCellValueFactory(data -> new SimpleStringProperty(formatSize(data.getValue())));
        modifiedColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModifiedAt().format(formatter)));
        pathColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPath().toString()));

        fileTable.setItems(visibleItems);
    }

    private void configureEvents() {
        fileTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                openSelected();
            }
        });

        pathField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                openPathFromField();
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> applySearch());
    }

    @FXML
    private void goBack() {
        navigationService.goBack();
        refreshDirectory();
    }

    @FXML
    private void goForward() {
        navigationService.goForward();
        refreshDirectory();
    }

    @FXML
    private void goHome() {
        navigationService.goHome();
        refreshDirectory();
    }

    @FXML
    private void refreshDirectory() {
        Path directory = navigationService.getCurrentDirectory();

        try {
            directoryItems = fileManagerService.listDirectory(directory);
            pathField.setText(directory.toString());
            applySearch();
            updateNavigationButtons();
            settingsManager.setLastDirectory(directory);
            settingsManager.save();
        } catch (IOException exception) {
            dialogManager.error("Ошибка открытия папки", exception.getMessage());
            statusLabel.setText("Папка недоступна");
        }
    }

    @FXML
    private void createFile() {
        dialogManager.input("Создать файл", "Имя файла:", "new-file.txt")
                .ifPresent(name -> runOperation(() -> fileManagerService.createFile(navigationService.getCurrentDirectory(), name)));
    }

    @FXML
    private void createDirectory() {
        dialogManager.input("Создать папку", "Имя папки:", "Новая папка")
                .ifPresent(name -> runOperation(() -> fileManagerService.createDirectory(navigationService.getCurrentDirectory(), name)));
    }

    @FXML
    private void openSelected() {
        FileTableModel selected = selectedItem();
        if (selected == null) {
            return;
        }

        Path path = selected.getPath();
        if (Files.isDirectory(path)) {
            navigationService.changeDirectory(path);
            refreshDirectory();
            return;
        }

        try {
            fileManagerService.open(path);
            statusLabel.setText("Открыт файл: " + selected.getName());
        } catch (IOException exception) {
            dialogManager.error("Ошибка открытия", exception.getMessage());
        }
    }

    @FXML
    private void copySelected() {
        FileTableModel selected = selectedItem();
        if (selected == null) {
            return;
        }

        Path targetDirectory = chooseDirectory("Копировать в папку");
        if (targetDirectory != null) {
            runOperation(() -> fileManagerService.copy(selected.getPath(), targetDirectory));
        }
    }

    @FXML
    private void moveSelected() {
        FileTableModel selected = selectedItem();
        if (selected == null) {
            return;
        }

        Path targetDirectory = chooseDirectory("Переместить в папку");
        if (targetDirectory != null) {
            runOperation(() -> fileManagerService.move(selected.getPath(), targetDirectory));
        }
    }

    @FXML
    private void renameSelected() {
        FileTableModel selected = selectedItem();
        if (selected == null) {
            return;
        }

        dialogManager.input("Переименовать", "Новое имя:", selected.getName())
                .ifPresent(name -> runOperation(() -> fileManagerService.rename(selected.getPath(), name)));
    }

    @FXML
    private void deleteSelected() {
        FileTableModel selected = selectedItem();
        if (selected == null) {
            return;
        }

        boolean confirmed = dialogManager.confirm("Удаление", "Удалить объект \"" + selected.getName() + "\"?");
        if (confirmed) {
            runOperation(() -> {
                fileManagerService.delete(selected.getPath());
                return selected.getPath();
            });
        }
    }

    private void openPathFromField() {
        Path path = Path.of(pathField.getText().trim());
        if (!Files.isDirectory(path)) {
            dialogManager.warning("Путь недоступен", "Указанный путь не является папкой.");
            pathField.setText(navigationService.getCurrentDirectory().toString());
            return;
        }

        navigationService.changeDirectory(path);
        refreshDirectory();
    }

    private void applySearch() {
        List<FileTableModel> filtered = searchService.filterByName(directoryItems, searchField.getText());
        visibleItems.setAll(filtered);
        statusLabel.setText("Элементов: " + filtered.size());
    }

    private FileTableModel selectedItem() {
        FileTableModel selected = fileTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            dialogManager.warning("Ничего не выбрано", "Выберите файл или папку в таблице.");
        }
        return selected;
    }

    private Path chooseDirectory(String title) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle(title);
        Path currentDirectory = navigationService.getCurrentDirectory();
        if (Files.isDirectory(currentDirectory)) {
            chooser.setInitialDirectory(currentDirectory.toFile());
        }

        java.io.File selected = chooser.showDialog(fileTable.getScene().getWindow());
        return selected == null ? null : selected.toPath();
    }

    private void runOperation(FileOperation operation) {
        try {
            Path result = operation.run();
            refreshDirectory();
            statusLabel.setText("Операция выполнена: " + result);
        } catch (IOException exception) {
            dialogManager.error("Ошибка операции", exception.getMessage());
        }
    }

    private void updateNavigationButtons() {
        backButton.setDisable(!navigationService.canGoBack());
        forwardButton.setDisable(!navigationService.canGoForward());
    }

    private String formatSize(FileTableModel item) {
        if (item.isDirectory()) {
            return "";
        }

        long bytes = item.getSize();
        if (bytes < 1024) {
            return bytes + " Б";
        }
        if (bytes < 1024 * 1024) {
            return String.format("%.1f КБ", bytes / 1024.0);
        }
        if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f МБ", bytes / 1024.0 / 1024.0);
        }
        return String.format("%.1f ГБ", bytes / 1024.0 / 1024.0 / 1024.0);
    }

    @FunctionalInterface
    private interface FileOperation {
        Path run() throws IOException;
    }
}
