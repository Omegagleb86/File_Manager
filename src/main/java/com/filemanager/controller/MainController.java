package com.filemanager.controller;

import com.filemanager.model.FileTableModel;
import com.filemanager.model.IconRule;
import com.filemanager.service.FileManagerService;
import com.filemanager.service.IconSettingsService;
import com.filemanager.service.NavigationService;
import com.filemanager.service.SearchService;
import com.filemanager.service.SettingsManager;
import com.filemanager.util.DialogManager;
import com.filemanager.util.SvgIconFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainController {

    private static final String DEFAULT_THEME_COLOR = "Серый";

    private final FileManagerService fileManagerService = new FileManagerService();
    private final SearchService searchService = new SearchService();
    private final SettingsManager settingsManager = new SettingsManager();
    private final IconSettingsService iconSettingsService = new IconSettingsService();
    private final DialogManager dialogManager = new DialogManager();
    private final SvgIconFactory svgIconFactory = new SvgIconFactory();
    private final ObservableList<FileTableModel> visibleItems = FXCollections.observableArrayList();
    private final ObservableList<IconRule> iconRules = FXCollections.observableArrayList();
    private final Map<String, String> themeClasses = createThemeClasses();

    private NavigationService navigationService;
    private List<FileTableModel> directoryItems = List.of();

    @FXML
    private BorderPane appRoot;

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
    private TableColumn<FileTableModel, String> iconColumn;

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
    private TableView<IconRule> iconRuleTable;

    @FXML
    private TableColumn<IconRule, String> iconPreviewColumn;

    @FXML
    private TableColumn<IconRule, String> ruleKindColumn;

    @FXML
    private TableColumn<IconRule, String> rulePatternColumn;

    @FXML
    private TableColumn<IconRule, String> ruleIconColumn;

    @FXML
    private TableColumn<IconRule, String> ruleSourceColumn;

    @FXML
    private ComboBox<String> ruleKindCombo;

    @FXML
    private TextField rulePatternField;

    @FXML
    private TextField ruleIconField;

    @FXML
    private Label settingsStatusLabel;

    @FXML
    private ComboBox<String> themeColorCombo;

    @FXML
    private Label customizationStatusLabel;

    @FXML
    public void initialize() {
        navigationService = new NavigationService(settingsManager.getLastDirectory());
        configureTable();
        configureSettings();
        configureCustomization();
        configureEvents();
        refreshDirectory();
    }

    private void configureTable() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        iconColumn.setCellValueFactory(data -> new SimpleStringProperty(
                iconSettingsService.resolveIcon(data.getValue().getPath(), data.getValue().isDirectory())
        ));
        iconColumn.setCellFactory(column -> svgCell(24));
        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        typeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        sizeColumn.setCellValueFactory(data -> new SimpleStringProperty(formatSize(data.getValue())));
        modifiedColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModifiedAt().format(formatter)));
        pathColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPath().toString()));

        fileTable.setItems(visibleItems);
    }

    private void configureSettings() {
        iconPreviewColumn.setCellValueFactory(data -> data.getValue().iconProperty());
        iconPreviewColumn.setCellFactory(column -> svgCell(24));
        ruleKindColumn.setCellValueFactory(data -> data.getValue().kindProperty());
        rulePatternColumn.setCellValueFactory(data -> data.getValue().patternProperty());
        ruleIconColumn.setCellValueFactory(data -> data.getValue().iconProperty());
        ruleSourceColumn.setCellValueFactory(data -> data.getValue().sourceProperty());

        ruleKindCombo.setItems(FXCollections.observableArrayList("extension", "name", "name-contains"));
        ruleKindCombo.getSelectionModel().select("extension");

        reloadIconRules();
    }

    private void configureCustomization() {
        themeColorCombo.setItems(FXCollections.observableArrayList(themeClasses.keySet()));

        String savedTheme = settingsManager.getThemeColor();
        String selectedTheme = themeClasses.containsKey(savedTheme) ? savedTheme : DEFAULT_THEME_COLOR;
        themeColorCombo.getSelectionModel().select(selectedTheme);
        applyThemeClass(selectedTheme);
    }

    private <T> TableCell<T, String> svgCell(double size) {
        return new TableCell<>() {
            @Override
            protected void updateItem(String iconPath, boolean empty) {
                super.updateItem(iconPath, empty);

                if (empty || iconPath == null || iconPath.isBlank()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                setText(null);
                setGraphic(svgIconFactory.createIcon(iconPath, size));
            }
        };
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

    @FXML
    private void chooseExternalIcon() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите SVG-иконку");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SVG", "*.svg"));

        java.io.File selected = chooser.showOpenDialog(iconRuleTable.getScene().getWindow());
        if (selected != null) {
            ruleIconField.setText(selected.toPath().toString());
            settingsStatusLabel.setText("Выбрана внешняя иконка");
        }
    }

    @FXML
    private void addIconRule() {
        String kind = ruleKindCombo.getValue();
        String pattern = rulePatternField.getText();
        String icon = ruleIconField.getText();

        if (kind == null || pattern == null || pattern.isBlank() || icon == null || icon.isBlank()) {
            dialogManager.warning("Правило не добавлено", "Укажите тип правила, значение и иконку.");
            return;
        }

        try {
            iconSettingsService.addUserRule(kind, pattern, icon);
            rulePatternField.clear();
            ruleIconField.clear();
            reloadIconRules();
            refreshDirectory();
            settingsStatusLabel.setText("Правило добавлено");
        } catch (IOException exception) {
            dialogManager.error("Ошибка сохранения", exception.getMessage());
        }
    }

    @FXML
    private void applyThemeColor() {
        String selectedTheme = themeColorCombo.getValue();
        if (selectedTheme == null || selectedTheme.isBlank()) {
            return;
        }

        applyThemeClass(selectedTheme);
        settingsManager.setThemeColor(selectedTheme);
        settingsManager.save();
        customizationStatusLabel.setText("Тема применена: " + selectedTheme);
    }

    private void reloadIconRules() {
        iconRules.setAll(iconSettingsService.getRules());
        iconRuleTable.setItems(iconRules);
    }

    private void applyThemeClass(String selectedTheme) {
        String themeClass = themeClasses.getOrDefault(selectedTheme, themeClasses.get(DEFAULT_THEME_COLOR));
        appRoot.getStyleClass().removeIf(styleClass -> styleClass.startsWith("theme-"));
        appRoot.getStyleClass().add(themeClass);
    }

    private Map<String, String> createThemeClasses() {
        Map<String, String> themes = new LinkedHashMap<>();
        themes.put("Серый", "theme-gray");
        themes.put("Синий", "theme-blue");
        themes.put("Зелёный", "theme-emerald");
        themes.put("Фиолетовый", "theme-violet");
        themes.put("Розовый", "theme-rose");
        themes.put("Янтарный", "theme-amber");
        themes.put("Bearded Oceanic", "theme-bearded-oceanic");
        themes.put("Bearded Coffee", "theme-bearded-coffee");
        themes.put("Bearded Earth", "theme-bearded-earth");
        themes.put("Bearded Monokai", "theme-bearded-monokai");
        themes.put("Bearded Ruby", "theme-bearded-ruby");
        themes.put("Bearded Gold", "theme-bearded-gold");
        themes.put("Bearded OLED", "theme-bearded-oled");
        return themes;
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
        fileTable.refresh();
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
