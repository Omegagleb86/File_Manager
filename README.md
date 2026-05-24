# Файловый менеджер на JavaFX

Учебный проект настольного файлового менеджера на Java. Приложение предназначено для просмотра файлов и папок, навигации по файловой системе и выполнения основных операций: создание, копирование, перемещение, переименование, удаление и открытие файлов.

Проект проектируется как JavaFX-приложение с FXML-разметкой, MVC-архитектурой и CSS-оформлением. Для стилизации учитывается готовый файл `tailwind-utilities.css`, который находится в корне текущей папки проекта.

## Назначение

Файловый менеджер должен предоставить простой графический интерфейс для работы с файлами без командной строки.

Основные возможности:

- просмотр содержимого текущей директории;
- переход между папками;
- кнопки навигации назад, вперёд, домой и обновить;
- адресная строка для ручного ввода пути;
- создание файлов и папок;
- удаление с подтверждением;
- копирование и перемещение;
- переименование;
- открытие файлов стандартной программой операционной системы;
- поиск файлов по имени;
- отображение имени, типа, размера, даты изменения и полного пути;
- поддержка drag-and-drop;
- сохранение последней открытой директории;
- оформление интерфейса через JavaFX CSS и Tailwind-подобные utility-классы.

## Используемые технологии

- Java 17 или новее;
- JavaFX;
- FXML;
- Maven;
- `java.nio.file` для работы с файловой системой;
- CSS для JavaFX;
- `tailwind-utilities.css` как набор готовых utility-классов для JavaFX.

## Файл `tailwind-utilities.css`

В проекте уже есть файл:

```text
tailwind-utilities.css
```

Он содержит Tailwind-подобные CSS-утилиты, адаптированные под JavaFX-свойства `-fx-*`.

Внутри файла есть группы утилит:

- `Containers Utilities` — отступы между элементами, например `hgap-*`, `vgap-*`;
- `Core Concepts Utilities` — базовые свойства отображения;
- `Spacing Utilities` — внутренние и внешние отступы;
- `Sizing Utilities` — размеры элементов;
- `Typography Utilities` — шрифты, размеры текста, насыщенность, цвет;
- `Background Utilities` — фоновые цвета;
- `Borders Utilities` — рамки и скругления;
- `Effects Utilities` — эффекты;
- `Transitions & Animation Utilities`;
- `Transforms Utilities`;
- `Interactivity Utilities`;
- `SVG Utilities`.

Для корректной структуры JavaFX-проекта этот файл лучше поместить в ресурсы:

```text
src/main/resources/com/filemanager/styles/tailwind-utilities.css
```

После этого его можно подключить при запуске приложения:

```java
scene.getStylesheets().add(
        Main.class.getResource("/com/filemanager/styles/tailwind-utilities.css").toExternalForm()
);
```

Также можно подключать собственную тему поверх utility-файла:

```java
scene.getStylesheets().add(
        Main.class.getResource("/com/filemanager/styles/tailwind-utilities.css").toExternalForm()
);
scene.getStylesheets().add(
        Main.class.getResource("/com/filemanager/styles/app.css").toExternalForm()
);
```

В этом случае `tailwind-utilities.css` отвечает за готовые классы, а `app.css` — за уникальный стиль файлового менеджера.

## Пример использования utility-классов в FXML

```xml
<VBox spacing="8" styleClass="p-4 bg-gray-100">
    <HBox spacing="8" styleClass="hgap-2">
        <Button text="Назад" styleClass="px-3 py-2 rounded-md bg-gray-200"/>
        <Button text="Вперёд" styleClass="px-3 py-2 rounded-md bg-gray-200"/>
        <TextField promptText="Путь к папке" styleClass="px-3 py-2"/>
    </HBox>
</VBox>
```

Важно: JavaFX CSS не полностью повторяет обычный браузерный CSS, поэтому utility-файл должен использоваться именно как набор классов для JavaFX-компонентов.

## Архитектура

Проект строится по MVC.

**Model** хранит данные, которые отображаются в интерфейсе. Основная модель — `FileTableModel`, описывающая файл или папку.

**View** отвечает за внешний вид. Это FXML-файлы и CSS-стили, включая `tailwind-utilities.css`.

**Controller** связывает интерфейс с логикой. Главный контроллер — `MainController`.

**Service** выполняет прикладные операции: работу с файлами, навигацию, поиск, drag-and-drop, сохранение настроек и переключение темы.

## Рекомендуемая структура проекта

```text
file-manager/
├── pom.xml
├── README.md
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
│       │           │   ├── NavigationService.java
│       │           │   ├── SearchService.java
│       │           │   ├── DragAndDropService.java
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
│                       ├── tailwind-utilities.css
│                       ├── app.css
│                       ├── light.css
│                       └── dark.css
```

## Основные модули

`Main` — точка входа. Загружает FXML, подключает CSS и показывает главное окно.

`MainController` — основной контроллер. Обрабатывает действия пользователя: навигацию, поиск, создание, удаление, копирование, перемещение, переименование и открытие файлов.

`FileTableModel` — модель строки таблицы. Хранит путь, имя, тип, размер, дату изменения и признак директории.

`FileManagerService` — сервис файловых операций. Работает с `Files`, `Path`, `DirectoryStream`, `Desktop`.

`NavigationService` — хранит текущую директорию и историю переходов назад и вперёд.

`SearchService` — фильтрует список файлов по имени.

`DragAndDropService` — отвечает за перетаскивание файлов и папок.

`SettingsManager` — сохраняет последнюю директорию и выбранную тему.

`ThemeManager` — подключает CSS-файлы и переключает темы.

`DialogManager` — показывает ошибки, предупреждения, информационные окна и подтверждения.

## Как должно работать приложение

При запуске файловый менеджер открывает последнюю сохранённую директорию. Если она недоступна, открывается домашняя папка пользователя.

В верхней части окна находится панель навигации с кнопками назад, вперёд, домой и обновить. Рядом расположена адресная строка. Пользователь может ввести путь вручную и нажать Enter.

Ниже находится панель операций с кнопками создания файла, создания папки, открытия, копирования, перемещения, переименования и удаления. Там же располагается поле поиска.

Основную область занимает таблица файлов. При двойном клике по папке выполняется переход внутрь папки. При двойном клике по файлу файл открывается стандартной программой операционной системы.

Удаление выполняется только после подтверждения. При ошибках доступа приложение не завершается, а показывает понятное сообщение.

## Пример `pom.xml`

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.filemanager</groupId>
    <artifactId>file-manager</artifactId>
    <version>1.0.0</version>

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

## Пример подключения стилей в `Main.java`

```java
package com.filemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/filemanager/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 700);

        scene.getStylesheets().add(
                Main.class.getResource("/com/filemanager/styles/tailwind-utilities.css").toExternalForm()
        );
        scene.getStylesheets().add(
                Main.class.getResource("/com/filemanager/styles/app.css").toExternalForm()
        );

        stage.setTitle("Файловый менеджер");
        stage.setMinWidth(900);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

## Пример FXML-разметки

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
        <VBox spacing="8" styleClass="p-3 bg-gray-100">
            <HBox spacing="8" styleClass="hgap-2">
                <Button fx:id="backButton" text="Назад" onAction="#goBack"/>
                <Button fx:id="forwardButton" text="Вперёд" onAction="#goForward"/>
                <Button text="Домой" onAction="#goHome"/>
                <Button text="Обновить" onAction="#refreshDirectory"/>
                <TextField fx:id="pathField" HBox.hgrow="ALWAYS" promptText="Путь к папке"/>
            </HBox>

            <HBox spacing="8" styleClass="hgap-2">
                <Button text="Файл" onAction="#createFile"/>
                <Button text="Папка" onAction="#createDirectory"/>
                <Button text="Открыть" onAction="#openSelected"/>
                <Button text="Копировать" onAction="#copySelected"/>
                <Button text="Переместить" onAction="#moveSelected"/>
                <Button text="Переименовать" onAction="#renameSelected"/>
                <Button text="Удалить" onAction="#deleteSelected" styleClass="danger-button"/>
                <TextField fx:id="searchField" HBox.hgrow="ALWAYS" promptText="Поиск по имени"/>
            </HBox>
        </VBox>
    </top>

    <center>
        <TableView fx:id="fileTable">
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
        <HBox styleClass="p-2 bg-gray-100">
            <Label fx:id="statusLabel" text="Готово"/>
        </HBox>
    </bottom>
</BorderPane>
```

## Пример собственного `app.css`

`tailwind-utilities.css` даёт набор утилит, но для специфичных элементов файлового менеджера удобно добавить отдельный файл `app.css`.

```css
.root {
    -fx-font-family: "Segoe UI", "Arial";
    -fx-font-size: 13px;
    -fx-background-color: #f5f7fa;
}

.button {
    -fx-background-radius: 6;
    -fx-border-radius: 6;
    -fx-padding: 7 12;
}

.danger-button {
    -fx-background-color: #fee2e2;
    -fx-text-fill: #991b1b;
}

.danger-button:hover {
    -fx-background-color: #fecaca;
}

.table-view {
    -fx-background-color: #ffffff;
    -fx-border-color: #d8dee9;
}
```

## Хранение настроек

Настройки можно хранить в файле:

```text
%USER_HOME%/.file-manager.properties
```

Пример:

```properties
lastDirectory=C:\\Users\\User\\Documents
theme=light
```

## Запуск

После создания Maven-структуры проект запускается командой:

```bash
mvn javafx:run
```

Сборка:

```bash
mvn clean package
```

Если проект открывается в IDE, нужно импортировать его как Maven-проект и запустить класс:

```text
com.filemanager.Main
```

## Тестирование

Нужно проверить:

- запуск приложения;
- открытие домашней папки;
- переход по директориям;
- кнопки назад, вперёд, домой и обновить;
- создание файла и папки;
- удаление с подтверждением;
- копирование и перемещение;
- переименование;
- открытие файлов;
- поиск по имени;
- drag-and-drop;
- корректную работу с кириллицей;
- обработку ошибок доступа;
- подключение `tailwind-utilities.css`;
- сохранение последней открытой директории.

## Итог

Файловый менеджер должен быть простым JavaFX-приложением с понятной MVC-структурой. Готовый файл `tailwind-utilities.css` используется как база для стилизации интерфейса через utility-классы, а собственные стили проекта лучше держать отдельно в `app.css`, `light.css` и `dark.css`.
