# Файловый менеджер на JavaFX

Учебный проект настольного файлового менеджера на Java. Приложение предназначено для просмотра файлов и папок, навигации по файловой системе и выполнения основных операций: создание, копирование, перемещение, переименование, удаление и открытие файлов.

Проект проектируется как JavaFX-приложение с FXML-разметкой, MVC-архитектурой и CSS-оформлением. Для стилизации используется файл `tailwind-utilities.css`, который лежит в папке исходников стилей.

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

В проекте есть файл:

```text
src/main/styles/tailwind-utilities.css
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

Рядом с ним находится `style.css`, где описываются говорящие классы через `@apply`:

```text
src/main/styles/style.css
```

JavaFX подключает не эти исходники, а сгенерированный файл из `target/generated-resources`:

```java
scene.getStylesheets().add(
        Main.class.getResource("/com/filemanager/styles/final_style.css").toExternalForm()
);
```

Стилизация строится через этот файл, но в FXML не нужно писать длинные наборы utility-классов. Для удобства используется `style.css` с говорящими классами и директивой `@apply`, а Java-препроцессор генерирует итоговый `final_style.css`.

## Пример использования стилей в FXML

```xml
<VBox spacing="8" styleClass="header">
    <HBox spacing="8" styleClass="navigation-bar">
        <Button text="Назад" styleClass="toolbar-button"/>
        <Button text="Вперёд" styleClass="toolbar-button"/>
        <TextField promptText="Путь к папке" styleClass="address-field"/>
    </HBox>
</VBox>
```

Классы `header`, `toolbar-button` и `address-field` описываются в `style.css` через `@apply`, а затем раскрываются препроцессором в обычные JavaFX CSS-свойства.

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
│   ├── build/
│   │   └── java/
│   │       └── com/
│   │           └── filemanager/
│   │               └── build/
│   │                   └── TailwindApplyPreprocessor.java
│   └── main/
│       ├── styles/
│       │   ├── tailwind-utilities.css
│       │   └── style.css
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
├── target/
│   └── generated-resources/
│       └── com/
│           └── filemanager/
│               └── styles/
│                   └── final_style.css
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
                Main.class.getResource("/com/filemanager/styles/final_style.css").toExternalForm()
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
            styleClass="app-root">

    <top>
        <VBox spacing="8" styleClass="header">
            <HBox spacing="8" styleClass="navigation-bar">
                <Button fx:id="backButton" text="Назад" onAction="#goBack" styleClass="toolbar-button"/>
                <Button fx:id="forwardButton" text="Вперёд" onAction="#goForward" styleClass="toolbar-button"/>
                <Button text="Домой" onAction="#goHome" styleClass="toolbar-button"/>
                <Button text="Обновить" onAction="#refreshDirectory" styleClass="toolbar-button"/>
                <TextField fx:id="pathField" HBox.hgrow="ALWAYS" promptText="Путь к папке" styleClass="address-field"/>
            </HBox>

            <HBox spacing="8" styleClass="action-bar">
                <Button text="Файл" onAction="#createFile" styleClass="primary-button"/>
                <Button text="Папка" onAction="#createDirectory" styleClass="primary-button"/>
                <Button text="Открыть" onAction="#openSelected" styleClass="toolbar-button"/>
                <Button text="Копировать" onAction="#copySelected" styleClass="toolbar-button"/>
                <Button text="Переместить" onAction="#moveSelected" styleClass="toolbar-button"/>
                <Button text="Переименовать" onAction="#renameSelected" styleClass="toolbar-button"/>
                <Button text="Удалить" onAction="#deleteSelected" styleClass="danger-button"/>
                <TextField fx:id="searchField" HBox.hgrow="ALWAYS" promptText="Поиск" styleClass="search-field"/>
            </HBox>
        </VBox>
    </top>

    <center>
        <TableView fx:id="fileTable" styleClass="file-table">
            <columns>
                <TableColumn fx:id="nameColumn" text="Имя" prefWidth="260"/>
                <TableColumn fx:id="typeColumn" text="Тип" prefWidth="100"/>
                <TableColumn fx:id="sizeColumn" text="Размер" prefWidth="120"/>
                <TableColumn fx:id="modifiedColumn" text="Изменён" prefWidth="170"/>
                <TableColumn fx:id="pathColumn" text="Путь" prefWidth="450"/>
            </columns>
        </TableView>
    </center>

    <bottom>
        <HBox styleClass="status-bar">
            <Label fx:id="statusLabel" text="Готово" styleClass="status-text"/>
        </HBox>
    </bottom>
</BorderPane>
```

## Оформление через Tailwind CSS и `@apply`

Отдельный `app.css` не создаётся. Разработчик пишет говорящие классы в `style.css`, а внутри них использует utility-классы из `tailwind-utilities.css`.

Например, кнопка удаления в FXML выглядит так:

```xml
<Button text="Удалить"
        onAction="#deleteSelected"
        styleClass="danger-button"/>
```

А в `style.css` она описывается так:

```css
.danger-button {
    @apply px-3 py-2 bg-red-100 rounded-md text-fill-red-900;
}
```

Адресная строка в FXML:

```xml
<TextField fx:id="pathField"
           HBox.hgrow="ALWAYS"
           promptText="Путь к папке"
           styleClass="address-field"/>
```

И её описание в `style.css`:

```css
.address-field {
    @apply px-3 py-2 bg-white border border-gray-300 rounded-md;
}
```

Такой подход оставляет FXML читаемым, а стили всё равно собираются только из Tailwind-подобных utility-классов.

## Препроцессор `@apply`

Так как в JavaFX CSS нельзя сделать один CSS-класс наследником другого CSS-класса, для проекта добавлен Java-препроцессор:

```text
src/build/java/com/filemanager/build/TailwindApplyPreprocessor.java
```

Он читает:

```text
src/main/styles/tailwind-utilities.css
src/main/styles/style.css
```

И создаёт итоговый файл:

```text
target/generated-resources/com/filemanager/styles/final_style.css
```

В `style.css` можно писать говорящие классы для FXML:

```css
.header {
    @apply p-4 bg-gray-100 border border-gray-300 rounded-md;
}

.danger-button {
    @apply px-3 py-2 bg-red-100 rounded-md text-fill-red-900;
}
```

После обработки в `target/generated-resources/com/filemanager/styles/final_style.css` получится обычный JavaFX CSS без `@apply`:

```css
.danger-button {
    -fx-padding: 8px 12px 8px 12px;
    -fx-background-color: #fee2e2;
    -fx-border-radius: 6px;
    -fx-text-fill: #7f1d1d;
}
```

Ручной запуск из корня проекта:

```bash
javac -d target/preprocessor-classes src/build/java/com/filemanager/build/TailwindApplyPreprocessor.java
java -cp target/preprocessor-classes com.filemanager.build.TailwindApplyPreprocessor src/main/styles/tailwind-utilities.css src/main/styles/style.css target/generated-resources/com/filemanager/styles/final_style.css
```

При обычном Maven-запуске это выполняется автоматически на фазе `generate-resources`:

```bash
mvn generate-resources
```

В JavaFX нужно подключать уже итоговый файл:

```java
scene.getStylesheets().add(
        Main.class.getResource("/com/filemanager/styles/final_style.css").toExternalForm()
);
```

Папка `target/generated-resources` подключена в `pom.xml` как ресурсная директория, поэтому `final_style.css` попадает в classpath приложения.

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

## Настройки иконок

В приложении есть вкладка `Настройки`, где можно управлять иконками файлов. Предустановленные правила лежат в JSON:

```text
src/main/resources/com/filemanager/config/icon-rules.json
```

Правило состоит из типа, значения и пути к SVG-иконке:

```json
{
  "kind": "extension",
  "pattern": "java",
  "icon": "/com/filemanager/images/java-svgrepo-com.svg",
  "source": "preset"
}
```

Поддерживаемые типы:

- `extension` — правило по расширению файла;
- `name` — точное имя файла;
- `name-contains` — часть имени файла;
- `folder` — правило для папок.

Если в имени файла есть `tailwind`, всегда применяется SVG-иконка Tailwind. Пользовательские правила добавляются через вкладку настроек: пользователь вручную выбирает SVG-файл кнопкой `Выбрать внешнюю SVG`, после чего путь к иконке подставляется в поле правила и сохраняется в файл:

```text
%USER_HOME%/.file-manager-icon-rules.json
```

Пользовательские правила имеют приоритет над предустановленными, кроме специального правила для `tailwind`.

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

Файловый менеджер должен быть простым JavaFX-приложением с понятной MVC-структурой. `src/main/styles/tailwind-utilities.css` используется как база стилизации, `src/main/styles/style.css` содержит говорящие классы с `@apply`, а JavaFX подключает сгенерированный `final_style.css`.
