# Документация проекта «Файловый менеджер»

## 1. Общая информация

**Название проекта:** Файловый менеджер (File Manager).

**Цель проекта:** разработать настольное приложение на Java для удобной работы с файлами и папками через графический пользовательский интерфейс.

**Назначение:** приложение предназначено для пользователей ПК, которым нужно просматривать содержимое директорий, создавать, копировать, перемещать, переименовывать, удалять и искать файлы без использования командной строки.

Файловый менеджер должен быть простым, понятным и достаточно быстрым. Основной акцент делается на базовых операциях с файловой системой, удобной навигации, обработке ошибок и аккуратном отображении информации о файлах.

## 2. Область применения

Приложение может использоваться на компьютерах с Windows, Linux и macOS при наличии установленной Java. Основной сценарий применения — повседневное управление файлами пользователя.

Проект является учебным, поэтому он должен демонстрировать:

- работу с файловой системой через `java.nio.file`;
- построение интерфейса на JavaFX;
- разделение проекта на слои по архитектуре MVC;
- обработку пользовательских действий;
- обработку ошибок доступа к файлам;
- хранение пользовательских настроек.

## 3. Анализ аналогов

При проектировании учитываются особенности популярных файловых менеджеров.

**Total Commander** имеет удобный двухпанельный интерфейс, поддержку архивов, FTP и плагинов, но может быть сложным для начинающих пользователей и выглядит устаревшим.

**Double Commander** похож на Total Commander, является бесплатным и кроссплатформенным, но некоторые функции могут работать менее стабильно, а интерфейс требует привыкания.

**Explorer** встроен в Windows, прост и понятен, но имеет ограниченный функционал и не поддерживает полноценный двухпанельный режим.

**Files** выглядит современно и поддерживает вкладки, но предъявляет более высокие требования к системе и зависит от современных версий Windows.

Вывод: проект должен сочетать простоту стандартного проводника, понятность интерфейса и основные функции классических файловых менеджеров. Не следует перегружать приложение редко используемыми возможностями.

## 4. Основные требования к функциональности

Приложение должно поддерживать следующие функции:

- просмотр файлов и папок в текущей директории;
- переход между директориями;
- переход в домашнюю папку пользователя;
- переход назад и вперёд по истории навигации;
- обновление текущей директории;
- создание нового файла;
- создание новой папки;
- удаление файлов и папок после подтверждения;
- копирование файлов и папок;
- перемещение файлов и папок;
- переименование файлов и папок;
- открытие файлов стандартными средствами операционной системы;
- поиск файлов по имени;
- сортировка файлов по имени, типу, размеру и дате изменения;
- отображение имени, размера, типа, даты изменения и пути;
- поддержка светлой и тёмной темы;
- сохранение последней открытой директории и выбранной темы.

## 5. Нефункциональные требования

**Производительность:** открытие обычной директории должно занимать менее двух секунд. Интерфейс не должен зависать при работе с папками среднего размера.

**Надёжность:** ошибки копирования, удаления, перемещения и открытия файлов должны перехватываться и показываться пользователю через диалоговые окна.

**Удобство:** интерфейс должен быть интуитивно понятным, с отдельными кнопками для основных операций.

**Совместимость:** приложение должно корректно работать с кириллицей, пробелами и специальными символами в именах файлов.

**Безопасность:** удаление выполняется только после подтверждения пользователя. Системные ошибки доступа не должны приводить к аварийному завершению программы.

## 6. Архитектура проекта

Для проекта используется архитектура MVC.

**Model** отвечает за данные, которые отображаются в интерфейсе. В проекте это класс `FileTableModel`, представляющий файл или папку в таблице.

**View** отвечает за внешний вид приложения. В проекте это FXML-файл `main-view.fxml` и CSS-файлы тем.

**Controller** связывает интерфейс с логикой программы. В проекте это класс `MainController`, который обрабатывает нажатия кнопок, двойной клик по файлу, поиск и обновление таблицы.

**Service** содержит прикладную логику. Сервисы выполняют файловые операции, навигацию, поиск и сохранение настроек.

Такое разделение упрощает поддержку проекта: интерфейс можно менять отдельно от файловых операций, а бизнес-логику можно тестировать без запуска JavaFX-окна.

## 7. Модули проекта

### 7.1 `Main`

Точка входа в приложение. Запускает JavaFX, загружает FXML-интерфейс, подключает CSS-стиль и показывает главное окно.

### 7.2 `MainController`

Главный контроллер интерфейса. Отвечает за:

- загрузку содержимого текущей папки;
- обработку кнопок навигации;
- создание файлов и папок;
- копирование, перемещение, удаление и переименование;
- открытие файла или папки двойным кликом;
- поиск по имени;
- переключение темы;
- вывод сообщений об ошибках.

### 7.3 `FileManagerService`

Сервис файловых операций. Содержит методы:

- `listDirectory`;
- `createFile`;
- `createDirectory`;
- `delete`;
- `copy`;
- `move`;
- `rename`;
- `open`;
- `exists`;
- `isSystemPath`.

### 7.4 `NavigationService`

Сервис навигации. Хранит текущую директорию и историю переходов. Поддерживает переход назад, вперёд, домой и в указанную директорию.

### 7.5 `SearchService`

Сервис поиска и фильтрации файлов по имени.

### 7.6 `SettingsManager`

Сервис пользовательских настроек. Сохраняет последнюю открытую директорию и выбранную тему в файл `.file-manager.properties` в домашней папке пользователя.

### 7.7 `DialogManager`

Вспомогательный класс для показа диалогов ошибок, предупреждений, информации и подтверждений.

### 7.8 `ThemeManager`

Сервис подключения CSS-тем. Позволяет переключаться между светлой и тёмной темой.

### 7.9 `FileTableModel`

Модель строки таблицы. Хранит путь, имя, тип, размер и дату изменения файла.

## 8. Как должно работать приложение

После запуска приложение открывает последнюю сохранённую директорию. Если такая директория отсутствует или недоступна, открывается домашняя папка пользователя.

В верхней части окна расположены кнопки навигации: назад, вперёд, домой и обновить. Рядом находится адресная строка с текущим путём. Пользователь может вручную ввести путь и нажать Enter.

Ниже находится панель действий: создать файл, создать папку, копировать, переместить, переименовать, удалить, открыть. Справа располагается поле поиска.

Основная часть окна — таблица файлов и папок. В ней отображаются:

- имя;
- тип;
- размер;
- дата изменения;
- полный путь.

При двойном клике по папке приложение переходит внутрь неё. При двойном клике по файлу файл открывается стандартной программой операционной системы.

При удалении файла или папки приложение показывает окно подтверждения. Если пользователь подтверждает операцию, объект удаляется. Если возникает ошибка доступа, приложение показывает сообщение об ошибке.

Копирование и перемещение работают через выбор целевой директории. Пользователь выбирает файл или папку в таблице, нажимает нужную кнопку и выбирает папку назначения.

Переименование работает через диалог ввода нового имени. После успешной операции таблица обновляется.

Поиск фильтрует текущий список файлов по имени. Если строка поиска пустая, отображается весь список текущей директории.

При закрытии приложения сохраняются последняя директория и выбранная тема.

## 9. Требования к интерфейсу

Интерфейс должен включать:

- главное окно приложения;
- верхнюю панель навигации;
- адресную строку;
- панель файловых операций;
- таблицу файлов;
- строку состояния;
- контекстные диалоги;
- светлую и тёмную тему.

Окно должно корректно масштабироваться. Таблица должна занимать основную часть пространства. Кнопки должны иметь короткие понятные подписи.

## 10. Требования к данным

Приложение работает напрямую с файловой системой и не копирует пользовательские данные во внутреннее хранилище.

Настройки приложения хранятся отдельно:

```text
%USER_HOME%/.file-manager.properties
```

Пример содержимого:

```properties
lastDirectory=C:\\Users\\User\\Documents
theme=light
```

## 11. Тестирование

Необходимо проверить:

- запуск приложения;
- открытие домашней папки;
- переход по директориям;
- работу кнопок назад и вперёд;
- создание файла;
- создание папки;
- удаление файла после подтверждения;
- отмену удаления;
- копирование файла;
- перемещение файла;
- переименование файла;
- открытие файла стандартной программой;
- поиск по имени;
- корректное отображение кириллицы;
- обработку недоступных директорий;
- сохранение настроек после закрытия.

Критерий приёмки: приложение выполняет основные операции с файлами, не завершается аварийно при ошибках доступа и показывает пользователю понятные сообщения.

## 12. Этапы разработки

1. Создать Maven-проект.
2. Подключить JavaFX.
3. Создать структуру пакетов.
4. Реализовать модель `FileTableModel`.
5. Реализовать сервис файловых операций.
6. Реализовать сервис навигации.
7. Реализовать менеджер настроек.
8. Создать FXML-интерфейс.
9. Реализовать главный контроллер.
10. Добавить CSS-темы.
11. Проверить основные сценарии работы.
12. Исправить ошибки и подготовить проект к сдаче.

## 13. Итоговая структура проекта и код

Ниже приведена примерная структура проекта и полный код файлов. Такой проект можно использовать как основу для рабочей реализации файлового менеджера.

### 13.1 Структура проекта

```text
file-manager/
├── pom.xml
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── com/
│       │       └── filemanager/
│       │           ├── Main.java
│       │           ├── controller/
│       │           │   └── MainController.java
│       │           ├── model/
│       │           │   └── FileTableModel.java
│       │           ├── service/
│       │           │   ├── FileManagerService.java
│       │           │   ├── DragAndDropService.java
│       │           │   ├── NavigationService.java
│       │           │   ├── SearchService.java
│       │           │   ├── SettingsManager.java
│       │           │   └── ThemeManager.java
│       │           └── util/
│       │               └── DialogManager.java
│       └── resources/
│           └── com/
│               └── filemanager/
│                   ├── view/
│                   │   └── main-view.fxml
│                   └── styles/
│                       ├── light.css
│                       └── dark.css
```

### 13.2 `pom.xml`

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.filemanager</groupId>
    <artifactId>file-manager</artifactId>
    <version>1.0.0</version>
    <name>File Manager</name>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <javafx.version>21.0.2</javafx.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
            </plugin>
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.filemanager/com.filemanager.Main</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 13.3 `module-info.java`

```java
module com.filemanager {
    requires java.desktop;
    requires javafx.controls;
    requires javafx.fxml;

    opens com.filemanager.controller to javafx.fxml;
    opens com.filemanager.model to javafx.base;

    exports com.filemanager;
}
```

### 13.4 `Main.java`

```java
package com.filemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/filemanager/view/main-view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1100, 700);

        String css = Main.class.getResource("/com/filemanager/styles/light.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Файловый менеджер");
        stage.setMinWidth(900);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.show();

        loader.<com.filemanager.controller.MainController>getController().applySavedTheme();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

### 13.5 `FileTableModel.java`

```java
package com.filemanager.model;

import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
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
    private final boolean directory;

    public FileTableModel(Path path) {
        this.path = new SimpleObjectProperty<>(path);
        this.name = new SimpleStringProperty(path.getFileName() == null ? path.toString() : path.getFileName().toString());
        this.directory = Files.isDirectory(path);
        this.type = new SimpleStringProperty(resolveType(path, directory));
        this.size = new SimpleLongProperty(resolveSize(path, directory));
        this.modifiedAt = new SimpleObjectProperty<>(resolveModifiedAt(path));
    }

    private String resolveType(Path path, boolean directory) {
        if (directory) {
            return "Папка";
        }

        String fileName = path.getFileName() == null ? "" : path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex > -1 && dotIndex < fileName.length() - 1) {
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

    public ObjectProperty<Path> pathProperty() {
        return path;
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

    public LongProperty sizeProperty() {
        return size;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt.get();
    }

    public ObjectProperty<LocalDateTime> modifiedAtProperty() {
        return modifiedAt;
    }

    public boolean isDirectory() {
        return directory;
    }
}
```

### 13.6 `FileManagerService.java`

```java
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
        if (directory == null || !Files.isDirectory(directory)) {
            throw new IOException("Указанный путь не является директорией.");
        }

        List<FileTableModel> files = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
            for (Path path : stream) {
                files.add(new FileTableModel(path));
            }
        }

        files.sort(Comparator
                .comparing(FileTableModel::isDirectory).reversed()
                .thenComparing(item -> item.getName().toLowerCase()));

        return files;
    }

    public Path createFile(Path directory, String fileName) throws IOException {
        validateDirectory(directory);
        validateName(fileName);

        Path target = directory.resolve(fileName);
        return Files.createFile(target);
    }

    public Path createDirectory(Path directory, String directoryName) throws IOException {
        validateDirectory(directory);
        validateName(directoryName);

        Path target = directory.resolve(directoryName);
        return Files.createDirectory(target);
    }

    public void delete(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            throw new IOException("Файл или папка не найдены.");
        }

        if (Files.isDirectory(path)) {
            deleteDirectory(path);
        } else {
            Files.delete(path);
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

    public Path move(Path source, Path targetDirectory) throws IOException {
        validateSource(source);
        validateDirectory(targetDirectory);

        Path target = uniqueTarget(targetDirectory.resolve(source.getFileName()));
        return Files.move(source, target);
    }

    public Path rename(Path source, String newName) throws IOException {
        validateSource(source);
        validateName(newName);

        Path parent = source.getParent();
        if (parent == null) {
            throw new IOException("Нельзя переименовать корневую директорию.");
        }

        Path target = parent.resolve(newName);

        if (Files.exists(target)) {
            throw new FileAlreadyExistsException("Объект с таким именем уже существует.");
        }

        return Files.move(source, target);
    }

    public void open(Path path) throws IOException {
        validateSource(path);

        if (!Desktop.isDesktopSupported()) {
            throw new IOException("Открытие файлов не поддерживается системой.");
        }

        Desktop.getDesktop().open(path.toFile());
    }

    public boolean exists(Path path) {
        return path != null && Files.exists(path);
    }

    public boolean isSystemPath(Path path) {
        if (path == null) {
            return false;
        }

        String normalized = path.toAbsolutePath().normalize().toString().toLowerCase();
        return normalized.equals("c:\\windows")
                || normalized.startsWith("c:\\windows\\system32")
                || normalized.startsWith("c:\\program files");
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

        for (int counter = 1; counter < 1000; counter++) {
            Path candidate = parent.resolve(baseName + " - копия " + counter + extension);
            if (!Files.exists(candidate)) {
                return candidate;
            }
        }

        throw new IOException("Не удалось подобрать свободное имя файла.");
    }

    private void validateDirectory(Path directory) throws IOException {
        if (directory == null || !Files.isDirectory(directory)) {
            throw new IOException("Директория не найдена.");
        }
    }

    private void validateSource(Path source) throws IOException {
        if (source == null || !Files.exists(source)) {
            throw new IOException("Исходный файл или папка не найдены.");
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
```

### 13.7 `NavigationService.java`

```java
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

        if (currentDirectory != null && !currentDirectory.equals(directory)) {
            backHistory.push(currentDirectory);
            forwardHistory.clear();
        }

        currentDirectory = directory;
    }

    public Path goBack() {
        if (backHistory.isEmpty()) {
            return currentDirectory;
        }

        forwardHistory.push(currentDirectory);
        currentDirectory = backHistory.pop();
        return currentDirectory;
    }

    public Path goForward() {
        if (forwardHistory.isEmpty()) {
            return currentDirectory;
        }

        backHistory.push(currentDirectory);
        currentDirectory = forwardHistory.pop();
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
```

### 13.8 `SearchService.java`

```java
package com.filemanager.service;

import com.filemanager.model.FileTableModel;

import java.util.List;

public class SearchService {

    public List<FileTableModel> filterByName(List<FileTableModel> source, String query) {
        if (source == null) {
            return List.of();
        }

        if (query == null || query.isBlank()) {
            return source;
        }

        String normalizedQuery = query.trim().toLowerCase();

        return source.stream()
                .filter(file -> file.getName().toLowerCase().contains(normalizedQuery))
                .toList();
    }
}
```

### 13.9 `DragAndDropService.java`

```java
package com.filemanager.service;

import com.filemanager.model.FileTableModel;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DragAndDropService {

    private final FileManagerService fileManagerService;

    public DragAndDropService(FileManagerService fileManagerService) {
        this.fileManagerService = fileManagerService;
    }

    public void enableDrag(TableView<FileTableModel> tableView) {
        tableView.setRowFactory(view -> {
            TableRow<FileTableModel> row = new TableRow<>();

            row.setOnDragDetected(event -> {
                if (row.isEmpty()) {
                    return;
                }

                FileTableModel item = row.getItem();
                Dragboard dragboard = row.startDragAndDrop(TransferMode.MOVE, TransferMode.COPY);

                ClipboardContent content = new ClipboardContent();
                content.putFiles(List.of(item.getPath().toFile()));
                dragboard.setContent(content);

                event.consume();
            });

            return row;
        });
    }

    public void enableDrop(TableView<FileTableModel> tableView, Path targetDirectory, Runnable afterDrop) {
        tableView.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY, TransferMode.MOVE);
            }

            event.consume();
        });

        tableView.setOnDragDropped(event -> {
            Dragboard dragboard = event.getDragboard();
            boolean success = false;

            if (dragboard.hasFiles() && targetDirectory != null && Files.isDirectory(targetDirectory)) {
                success = moveDraggedFiles(dragboard.getFiles(), targetDirectory);

                if (afterDrop != null) {
                    afterDrop.run();
                }
            }

            event.setDropCompleted(success);
            event.consume();
        });
    }

    public boolean moveDraggedFiles(List<File> files, Path targetDirectory) {
        boolean success = true;

        for (File file : files) {
            try {
                fileManagerService.move(file.toPath(), targetDirectory);
            } catch (IOException exception) {
                success = false;
            }
        }

        return success;
    }
}
```

### 13.10 `SettingsManager.java`

```java
package com.filemanager.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SettingsManager {

    private static final String LAST_DIRECTORY = "lastDirectory";
    private static final String THEME = "theme";

    private final Path settingsPath;
    private final Properties properties = new Properties();

    public SettingsManager() {
        settingsPath = Path.of(System.getProperty("user.home"), ".file-manager.properties");
        load();
    }

    public void load() {
        if (!Files.exists(settingsPath)) {
            return;
        }

        try (InputStream inputStream = Files.newInputStream(settingsPath)) {
            properties.load(inputStream);
        } catch (IOException ignored) {
            properties.clear();
        }
    }

    public void save() {
        try (OutputStream outputStream = Files.newOutputStream(settingsPath)) {
            properties.store(outputStream, "File Manager settings");
        } catch (IOException ignored) {
            // Настройки не критичны для работы приложения.
        }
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

    public String getTheme() {
        return properties.getProperty(THEME, "light");
    }

    public void setTheme(String theme) {
        if ("dark".equals(theme)) {
            properties.setProperty(THEME, "dark");
        } else {
            properties.setProperty(THEME, "light");
        }
    }
}
```

### 13.11 `ThemeManager.java`

```java
package com.filemanager.service;

import com.filemanager.Main;
import javafx.scene.Scene;

public class ThemeManager {

    private static final String LIGHT_THEME = "/com/filemanager/styles/light.css";
    private static final String DARK_THEME = "/com/filemanager/styles/dark.css";

    private String currentTheme = "light";

    public void applyTheme(Scene scene, String theme) {
        if (scene == null) {
            return;
        }

        scene.getStylesheets().clear();

        String cssPath = "dark".equals(theme) ? DARK_THEME : LIGHT_THEME;
        String css = Main.class.getResource(cssPath).toExternalForm();
        scene.getStylesheets().add(css);
        currentTheme = "dark".equals(theme) ? "dark" : "light";
    }

    public String toggleTheme(Scene scene) {
        String nextTheme = "dark".equals(currentTheme) ? "light" : "dark";
        applyTheme(scene, nextTheme);
        return nextTheme;
    }

    public String getCurrentTheme() {
        return currentTheme;
    }
}
```

### 13.12 `DialogManager.java`

```java
package com.filemanager.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class DialogManager {

    public void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    public void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    public void showInformation(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    public boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public Optional<String> showTextInput(String title, String message, String defaultValue) {
        TextInputDialog dialog = new TextInputDialog(defaultValue == null ? "" : defaultValue);
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(message);

        return dialog.showAndWait()
                .map(String::trim)
                .filter(value -> !value.isBlank());
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
```

### 13.13 `MainController.java`

```java
package com.filemanager.controller;

import com.filemanager.model.FileTableModel;
import com.filemanager.service.DragAndDropService;
import com.filemanager.service.FileManagerService;
import com.filemanager.service.NavigationService;
import com.filemanager.service.SearchService;
import com.filemanager.service.SettingsManager;
import com.filemanager.service.ThemeManager;
import com.filemanager.util.DialogManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainController {

    private final FileManagerService fileManagerService = new FileManagerService();
    private final DragAndDropService dragAndDropService = new DragAndDropService(fileManagerService);
    private final SearchService searchService = new SearchService();
    private final SettingsManager settingsManager = new SettingsManager();
    private final DialogManager dialogManager = new DialogManager();
    private final ThemeManager themeManager = new ThemeManager();

    private NavigationService navigationService;
    private final ObservableList<FileTableModel> tableItems = FXCollections.observableArrayList();
    private List<FileTableModel> currentDirectoryItems = List.of();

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
        configureDragAndDrop();
        refreshDirectory();
    }

    private void configureTable() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        typeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        sizeColumn.setCellValueFactory(data -> new SimpleStringProperty(formatSize(data.getValue())));
        modifiedColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModifiedAt().format(formatter)));
        pathColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPath().toString()));

        fileTable.setItems(tableItems);
    }

    private void configureEvents() {
        fileTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                openSelected();
            }
        });

        pathField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                openPathFromAddressBar();
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> applySearch());
    }

    private void configureDragAndDrop() {
        dragAndDropService.enableDrag(fileTable);
        dragAndDropService.enableDrop(
                fileTable,
                navigationService.getCurrentDirectory(),
                this::refreshDirectory
        );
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
            currentDirectoryItems = fileManagerService.listDirectory(directory);
            dragAndDropService.enableDrop(fileTable, directory, this::refreshDirectory);
            pathField.setText(directory.toString());
            applySearch();
            updateNavigationButtons();
            updateStatus("Открыта папка: " + directory);
            settingsManager.setLastDirectory(directory);
            settingsManager.save();
        } catch (IOException exception) {
            dialogManager.showError("Ошибка открытия папки", exception.getMessage());
            updateStatus("Не удалось открыть папку.");
        }
    }

    @FXML
    private void createFile() {
        dialogManager.showTextInput("Создать файл", "Введите имя файла:", "new-file.txt")
                .ifPresent(name -> runFileOperation(() -> fileManagerService.createFile(navigationService.getCurrentDirectory(), name)));
    }

    @FXML
    private void createDirectory() {
        dialogManager.showTextInput("Создать папку", "Введите имя папки:", "Новая папка")
                .ifPresent(name -> runFileOperation(() -> fileManagerService.createDirectory(navigationService.getCurrentDirectory(), name)));
    }

    @FXML
    private void deleteSelected() {
        FileTableModel selected = getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean confirmed = dialogManager.showConfirmation(
                "Удаление",
                "Удалить объект \"" + selected.getName() + "\"?"
        );

        if (confirmed) {
            runFileOperation(() -> {
                fileManagerService.delete(selected.getPath());
                return selected.getPath();
            });
        }
    }

    @FXML
    private void copySelected() {
        FileTableModel selected = getSelectedItem();

        if (selected == null) {
            return;
        }

        Path targetDirectory = chooseDirectory("Выберите папку для копирования");

        if (targetDirectory != null) {
            runFileOperation(() -> fileManagerService.copy(selected.getPath(), targetDirectory));
        }
    }

    @FXML
    private void moveSelected() {
        FileTableModel selected = getSelectedItem();

        if (selected == null) {
            return;
        }

        Path targetDirectory = chooseDirectory("Выберите папку для перемещения");

        if (targetDirectory != null) {
            runFileOperation(() -> fileManagerService.move(selected.getPath(), targetDirectory));
        }
    }

    @FXML
    private void renameSelected() {
        FileTableModel selected = getSelectedItem();

        if (selected == null) {
            return;
        }

        dialogManager.showTextInput("Переименование", "Введите новое имя:", selected.getName())
                .ifPresent(name -> runFileOperation(() -> fileManagerService.rename(selected.getPath(), name)));
    }

    @FXML
    private void openSelected() {
        FileTableModel selected = getSelectedItem();

        if (selected == null) {
            return;
        }

        Path selectedPath = selected.getPath();

        if (Files.isDirectory(selectedPath)) {
            navigationService.changeDirectory(selectedPath);
            refreshDirectory();
            return;
        }

        try {
            fileManagerService.open(selectedPath);
            updateStatus("Открыт файл: " + selected.getName());
        } catch (IOException exception) {
            dialogManager.showError("Ошибка открытия файла", exception.getMessage());
        }
    }

    @FXML
    private void toggleTheme() {
        Scene scene = fileTable.getScene();
        String theme = themeManager.toggleTheme(scene);
        settingsManager.setTheme(theme);
        settingsManager.save();
    }

    private void openPathFromAddressBar() {
        Path path = Path.of(pathField.getText().trim());

        if (!Files.isDirectory(path)) {
            dialogManager.showWarning("Путь недоступен", "Указанный путь не является папкой.");
            pathField.setText(navigationService.getCurrentDirectory().toString());
            return;
        }

        navigationService.changeDirectory(path);
        refreshDirectory();
    }

    private void applySearch() {
        List<FileTableModel> filteredItems = searchService.filterByName(currentDirectoryItems, searchField.getText());
        tableItems.setAll(filteredItems);
        updateStatus("Элементов: " + filteredItems.size());
    }

    private FileTableModel getSelectedItem() {
        FileTableModel selected = fileTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            dialogManager.showWarning("Нет выбора", "Выберите файл или папку в таблице.");
        }

        return selected;
    }

    private Path chooseDirectory(String title) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle(title);
        chooser.setInitialDirectory(navigationService.getCurrentDirectory().toFile());

        Window window = fileTable.getScene().getWindow();
        java.io.File selected = chooser.showDialog(window);

        return selected == null ? null : selected.toPath();
    }

    private void runFileOperation(FileOperation operation) {
        try {
            Path result = operation.run();
            refreshDirectory();
            updateStatus("Операция выполнена: " + result);
        } catch (IOException exception) {
            dialogManager.showError("Ошибка операции", exception.getMessage());
        }
    }

    private void updateNavigationButtons() {
        backButton.setDisable(!navigationService.canGoBack());
        forwardButton.setDisable(!navigationService.canGoForward());
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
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

    public void applySavedTheme() {
        themeManager.applyTheme(fileTable.getScene(), settingsManager.getTheme());
    }

    @FunctionalInterface
    private interface FileOperation {
        Path run() throws IOException;
    }
}
```

Примечание: метод `applySavedTheme` можно вызвать после показа окна, если потребуется применять сохранённую тему сразу при старте. В простейшем варианте приложение стартует со светлой темой, а выбранная тема сохраняется после переключения.

### 13.14 `main-view.fxml`

```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.TableColumn?>
<?import javafx.scene.control.TableView?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.layout.BorderPane?>
<?import javafx.scene.layout.HBox?>
<?import javafx.scene.layout.VBox?>

<BorderPane xmlns="http://javafx.com/javafx/21"
            xmlns:fx="http://javafx.com/fxml/1"
            fx:controller="com.filemanager.controller.MainController"
            styleClass="root">

    <top>
        <VBox spacing="8" styleClass="top-panel">
            <padding>
                <Insets top="10" right="10" bottom="8" left="10"/>
            </padding>

            <HBox spacing="8">
                <Button fx:id="backButton" text="Назад" onAction="#goBack"/>
                <Button fx:id="forwardButton" text="Вперёд" onAction="#goForward"/>
                <Button text="Домой" onAction="#goHome"/>
                <Button text="Обновить" onAction="#refreshDirectory"/>
                <TextField fx:id="pathField" HBox.hgrow="ALWAYS" promptText="Путь к папке"/>
            </HBox>

            <HBox spacing="8">
                <Button text="Файл" onAction="#createFile"/>
                <Button text="Папка" onAction="#createDirectory"/>
                <Button text="Открыть" onAction="#openSelected"/>
                <Button text="Копировать" onAction="#copySelected"/>
                <Button text="Переместить" onAction="#moveSelected"/>
                <Button text="Переименовать" onAction="#renameSelected"/>
                <Button text="Удалить" onAction="#deleteSelected" styleClass="danger-button"/>
                <Button text="Тема" onAction="#toggleTheme"/>
                <TextField fx:id="searchField" HBox.hgrow="ALWAYS" promptText="Поиск по имени"/>
            </HBox>
        </VBox>
    </top>

    <center>
        <TableView fx:id="fileTable" styleClass="file-table">
            <columns>
                <TableColumn fx:id="nameColumn" text="Имя" prefWidth="260"/>
                <TableColumn fx:id="typeColumn" text="Тип" prefWidth="100"/>
                <TableColumn fx:id="sizeColumn" text="Размер" prefWidth="110"/>
                <TableColumn fx:id="modifiedColumn" text="Изменён" prefWidth="160"/>
                <TableColumn fx:id="pathColumn" text="Путь" prefWidth="420"/>
            </columns>
        </TableView>
    </center>

    <bottom>
        <HBox styleClass="status-bar">
            <padding>
                <Insets top="6" right="10" bottom="6" left="10"/>
            </padding>
            <Label fx:id="statusLabel" text="Готово"/>
        </HBox>
    </bottom>
</BorderPane>
```

### 13.15 `light.css`

```css
.root {
    -fx-font-family: "Segoe UI", "Arial";
    -fx-font-size: 13px;
    -fx-background-color: #f5f7fa;
}

.top-panel {
    -fx-background-color: #ffffff;
    -fx-border-color: #d8dee9;
    -fx-border-width: 0 0 1 0;
}

.button {
    -fx-background-color: #e8eef7;
    -fx-text-fill: #1f2937;
    -fx-background-radius: 6;
    -fx-border-radius: 6;
    -fx-padding: 7 12;
}

.button:hover {
    -fx-background-color: #dbe7f6;
}

.danger-button {
    -fx-background-color: #fee2e2;
    -fx-text-fill: #991b1b;
}

.danger-button:hover {
    -fx-background-color: #fecaca;
}

.text-field {
    -fx-background-color: #ffffff;
    -fx-border-color: #cbd5e1;
    -fx-border-radius: 6;
    -fx-background-radius: 6;
    -fx-padding: 7 10;
}

.file-table {
    -fx-background-color: #ffffff;
    -fx-border-color: #d8dee9;
}

.table-view .column-header-background {
    -fx-background-color: #eef2f7;
}

.table-row-cell:selected {
    -fx-background-color: #bfdbfe;
}

.status-bar {
    -fx-background-color: #ffffff;
    -fx-border-color: #d8dee9;
    -fx-border-width: 1 0 0 0;
}
```

### 13.16 `dark.css`

```css
.root {
    -fx-font-family: "Segoe UI", "Arial";
    -fx-font-size: 13px;
    -fx-background-color: #111827;
}

.top-panel {
    -fx-background-color: #1f2937;
    -fx-border-color: #374151;
    -fx-border-width: 0 0 1 0;
}

.button {
    -fx-background-color: #374151;
    -fx-text-fill: #f9fafb;
    -fx-background-radius: 6;
    -fx-border-radius: 6;
    -fx-padding: 7 12;
}

.button:hover {
    -fx-background-color: #4b5563;
}

.danger-button {
    -fx-background-color: #7f1d1d;
    -fx-text-fill: #fee2e2;
}

.danger-button:hover {
    -fx-background-color: #991b1b;
}

.text-field {
    -fx-background-color: #111827;
    -fx-text-fill: #f9fafb;
    -fx-prompt-text-fill: #9ca3af;
    -fx-border-color: #4b5563;
    -fx-border-radius: 6;
    -fx-background-radius: 6;
    -fx-padding: 7 10;
}

.file-table {
    -fx-background-color: #111827;
    -fx-border-color: #374151;
}

.table-view .column-header-background {
    -fx-background-color: #1f2937;
}

.table-view .column-header,
.table-view .filler {
    -fx-background-color: #1f2937;
}

.table-view .label {
    -fx-text-fill: #f9fafb;
}

.table-row-cell {
    -fx-background-color: #111827;
    -fx-text-fill: #f9fafb;
}

.table-row-cell:selected {
    -fx-background-color: #2563eb;
}

.status-bar {
    -fx-background-color: #1f2937;
    -fx-border-color: #374151;
    -fx-border-width: 1 0 0 0;
}

.status-bar .label {
    -fx-text-fill: #f9fafb;
}
```

## 14. Как запустить проект

После создания файлов проект можно запустить командой:

```bash
mvn javafx:run
```

Для сборки:

```bash
mvn clean package
```

Если используется IDE, нужно открыть папку проекта как Maven-проект и запустить класс `com.filemanager.Main`.

## 15. Заключение

Проект «Файловый менеджер» представляет собой настольное JavaFX-приложение для базового управления файлами и папками. Архитектура MVC делает проект понятным и расширяемым. Сервисы отделяют файловые операции от интерфейса, а контроллер связывает действия пользователя с логикой приложения.

Предложенная структура и код покрывают основные требования: просмотр директорий, навигацию, создание, удаление, копирование, перемещение, переименование, открытие файлов, поиск, отображение метаданных, обработку ошибок и сохранение настроек.
