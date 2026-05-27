# Файловый менеджер на JavaFX

Учебное настольное приложение на JavaFX для просмотра директорий и выполнения базовых операций с файлами: создание, открытие, копирование, перемещение, переименование, удаление, drag and drop и поиск.

Интерфейс сейчас сделан как рабочий каркас: вкладка файлового менеджера с иконочной панелью действий, вкладка настроек с разделами `Иконки` и `Кастомизация`, таблица файлов с иконками и переключение цветовой темы. Визуальная конкретика может дорабатываться дальше через `style.css` и Tailwind-подобные utility-классы.

## Возможности

- просмотр файлов и папок текущей директории;
- переход назад, вперёд, домой и обновление директории;
- ручной ввод пути в адресную строку;
- создание файла и папки через иконки на панели действий;
- открытие файла системной программой двойным кликом;
- копирование, перемещение и переименование;
- перемещение файла или папки drag and drop на строку папки;
- удаление выбранного объекта клавишей `Del`;
- поиск по имени;
- отображение имени, типа, размера, даты изменения, пути и иконки;
- отложенное обновление таблицы при старте, чтобы иконки файлов прорисовывались сразу после открытия;
- вкладка `Настройки` с разделами `Иконки` и `Кастомизация`;
- предустановленные иконки из JSON;
- добавление пользовательских SVG-иконок вручную;
- специальное правило для файлов, в имени которых есть `tailwind`;
- выбор цветовой темы из готовых Tailwind-цветов;
- иконка приложения из PNG-файлов 16, 32, 48 и 64 px.

## Технологии

- Java 17+;
- JavaFX;
- FXML;
- Maven;
- `java.nio.file`;
- JavaFX CSS;
- Java-препроцессор `@apply`;
- Tailwind-подобный CSS-файл `src/main/styles/tailwind-utilities.css`.

## Структура проекта

```text
file-manager/
├── pom.xml
├── README.md
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── com/filemanager/
│       │       ├── Main.java
│       │       ├── build/TailwindApplyPreprocessor.java
│       │       ├── controller/MainController.java
│       │       ├── model/FileTableModel.java
│       │       ├── model/IconRule.java
│       │       ├── service/FileManagerService.java
│       │       ├── service/IconSettingsService.java
│       │       ├── service/NavigationService.java
│       │       ├── service/SearchService.java
│       │       ├── service/SettingsManager.java
│       │       ├── util/DialogManager.java
│       │       └── util/SvgIconFactory.java
│       ├── resources/
│       │   └── com/filemanager/
│       │       ├── config/icon-rules.json
│       │       ├── images/
│       │       ├── images/app/
│       │       │   ├── icon-project_16px.png
│       │       │   ├── icon-project_32px.png
│       │       │   ├── icon-project_48px.png
│       │       │   ├── icon-project_64px.png
│       │       │   └── icon-project.svg
│       │       ├── images/functions/
│       │       │   ├── back-svgrepo-com.svg
│       │       │   ├── file-plus-svgrepo-com.svg
│       │       │   ├── folder-svgrepo-com.svg
│       │       │   ├── home-svgrepo-com.svg
│       │       │   ├── reload-svgrepo-com.svg
│       │       │   └── rename-svgrepo-com.svg
│       │       └── view/main-view.fxml
│       └── styles/
│           ├── style.css
│           └── tailwind-utilities.css
└── target/
    └── generated-resources/
        └── com/filemanager/styles/final_style.css
```

`target/generated-resources/.../final_style.css` создаётся автоматически и не является исходником. Исходные стили лежат в `src/main/styles`.

## Основные модули

`Main` — точка входа. Загружает FXML, подключает `final_style.css`, ставит PNG-иконки приложения и открывает главное окно.

`MainController` — главный контроллер. Управляет вкладкой файлов, вкладкой настроек, таблицами, иконочной панелью действий, drag and drop, удалением через `Del`, добавлением правил иконок и выбором цветовой темы.

`FileTableModel` — модель строки таблицы файлов.

`IconRule` — модель правила выбора иконки.

`FileManagerService` — операции с файловой системой.

`IconSettingsService` — загрузка предустановленных правил из JSON, сохранение пользовательских правил и выбор иконки для файла.

`NavigationService` — история переходов между директориями.

`SearchService` — фильтрация файлов по имени.

`SettingsManager` — сохранение последней открытой директории и выбранной цветовой темы.

`DialogManager` — окна ошибок, предупреждений, подтверждений и ввода.

`SvgIconFactory` — отображение SVG-иконок внутри таблиц через JavaFX `WebView`.

## Стили и `@apply`

В FXML используются говорящие классы:

```xml
<Button fx:id="refreshButton" onAction="#refreshDirectory" styleClass="icon-button"/>
```

Сами классы описываются в `src/main/styles/style.css`:

```css
.address-field {
    @apply px-3 py-2 bg-gray-200 rounded-md text-fill-gray-800;
}
```

Препроцессор [TailwindApplyPreprocessor.java](src/main/java/com/filemanager/build/TailwindApplyPreprocessor.java) читает:

```text
src/main/styles/tailwind-utilities.css
src/main/styles/style.css
```

и генерирует:

```text
target/generated-resources/com/filemanager/styles/final_style.css
```

Maven запускает этот шаг автоматически на фазе `generate-resources`.

Ручной запуск:

```bash
javac -d target/preprocessor-classes src/main/java/com/filemanager/build/TailwindApplyPreprocessor.java
java -cp target/preprocessor-classes com.filemanager.build.TailwindApplyPreprocessor
```

Препроцессор также принимает пути явно: Tailwind utilities, исходный `style.css` и выходной `final_style.css`.

## Главное Окно

Верхняя панель файлового менеджера разделена на две строки:

- панель действий с SVG-иконками для `Назад`, `Вперёд`, `Домой`, `Обновить`, создания файла, создания папки и переименования;
- строка текущей директории и поиска.

Кнопка `Открыть` не выводится в интерфейсе: файл открывается двойным кликом по строке таблицы. Кнопка `Удалить` также убрана: удаление выполняется клавишей `Del` по выбранной строке.

SVG-иконки панели действий лежат в:

```text
src/main/resources/com/filemanager/images/functions
```

Отдельной иконки `Вперёд` нет, поэтому используется зеркальное отображение `back-svgrepo-com.svg`.

При запуске приложения директория обновляется сразу, а затем дополнительно через `Platform.runLater`, чтобы после первого показа окна таблица перерисовала строки и SVG-иконки.

## Drag And Drop

В таблице файлов можно перемещать объекты мышью:

- зажать строку файла или папки;
- перетащить её на строку папки;
- отпустить мышь, чтобы объект переместился в эту папку.

Нельзя переместить объект в самого себя, в текущую родительскую папку или папку внутрь её же потомка. Если в целевой папке уже есть объект с таким именем, используется логика `FileManagerService.move`, которая подбирает свободное имя.

## Иконки файлов

Предустановленные правила лежат в:

```text
src/main/resources/com/filemanager/config/icon-rules.json
```

Пример правила:

```json
{
  "kind": "extension",
  "pattern": "java",
  "icon": "/com/filemanager/images/java-svgrepo-com.svg",
  "source": "preset"
}
```

Поддерживаемые типы правил:

- `extension` — по расширению файла;
- `name` — по точному имени файла;
- `name-contains` — по части имени файла;
- `folder` — для папок.

Если имя файла содержит `tailwind`, всегда применяется:

```text
/com/filemanager/images/tailwind-svgrepo-com.svg
```

Пользователь может добавить своё правило во вкладке `Настройки` -> `Иконки`: выбрать тип правила, указать значение и вручную выбрать SVG-файл кнопкой `Выбрать внешнюю SVG`.

Пользовательские правила сохраняются в:

```text
%USER_HOME%/.file-manager-icon-rules.json
```

Пользовательские правила имеют приоритет над предустановленными, кроме специального правила для `tailwind`.

## Кастомизация

Во вкладке `Настройки` -> `Кастомизация` пользователь выбирает базовый цвет темы из готового списка:

- `Серый`;
- `Синий`;
- `Зелёный`;
- `Фиолетовый`;
- `Розовый`;
- `Янтарный`;
- `Bearded Oceanic`;
- `Bearded Coffee`;
- `Bearded Earth`;
- `Bearded Monokai`;
- `Bearded Ruby`;
- `Bearded Gold`;
- `Bearded OLED`.

Контроллер добавляет корневому контейнеру класс темы, например `theme-blue`. В `src/main/styles/style.css` для этих классов описаны связанные элементы интерфейса:

```css
.theme-blue .header,
.theme-blue .navigation-bar,
.theme-blue .action-bar,
.theme-blue .settings-header,
.theme-blue .settings-form,
.theme-blue .status-bar {
    @apply bg-blue-100 border-blue-300;
}
```

После обработки препроцессором эти `@apply` превращаются в обычные JavaFX CSS-свойства в `final_style.css`. Поэтому один выбранный цвет меняет фон, панели, кнопки и другие связанные элементы темы.

Таблицы файлов и правил иконок специально оформлены как более тёмная поверхность выбранной темы: отдельно окрашиваются `TableView`, заголовки колонок, строки, ячейки и выбранная строка. Семейство `Bearded` вдохновлено расширением VS Code `Bearded Theme`, где есть варианты Oceanic, Coffee, Earth, Monokai, Black & Ruby, Black & Gold и OLED.

## Иконка приложения

Иконки окна и панели задач подключаются в `Main.java` из PNG-файлов:

```text
src/main/resources/com/filemanager/images/app/icon-project_16px.png
src/main/resources/com/filemanager/images/app/icon-project_32px.png
src/main/resources/com/filemanager/images/app/icon-project_48px.png
src/main/resources/com/filemanager/images/app/icon-project_64px.png
```

SVG-исходник также лежит рядом:

```text
src/main/resources/com/filemanager/images/app/icon-project.svg
```

## Настройки приложения

Последняя открытая директория и выбранная цветовая тема сохраняются в:

```text
%USER_HOME%/.file-manager.properties
```

Пример:

```properties
lastDirectory=C:\\Users\\User\\Documents
themeColor=Синий
```

## Maven и запуск

В `pom.xml` подключены:

- `javafx-base`;
- `javafx-graphics`;
- `javafx-controls`;
- `javafx-fxml`;
- `javafx-web`;
- `maven-antrun-plugin` для генерации `final_style.css`;
- `javafx-maven-plugin` для запуска JavaFX-приложения.

Запуск:

```bash
mvn javafx:run
```

Сборка:

```bash
mvn clean package
```

Генерация CSS без запуска приложения:

```bash
mvn generate-resources
```

В IDE проект нужно импортировать как Maven-проект и запускать класс:

```text
com.filemanager.Main
```

## Что проверить вручную

- запуск приложения;
- отображение иконки окна и панели задач;
- открытие домашней или последней директории;
- автоматическое повторное обновление таблицы после старта;
- переходы назад, вперёд, домой и обновление;
- создание файла и папки;
- открытие двойным кликом;
- копирование, перемещение и переименование;
- перемещение файлов drag and drop в папку;
- удаление выбранного объекта клавишей `Del`;
- поиск по имени;
- отображение иконок файлов по JSON-правилам;
- специальное правило для `tailwind`;
- добавление пользовательской SVG-иконки во вкладке `Настройки` -> `Иконки`;
- переключение цветовой темы во вкладке `Настройки` -> `Кастомизация`;
- сохранение выбранной темы в `%USER_HOME%/.file-manager.properties`;
- сохранение пользовательских правил в `%USER_HOME%/.file-manager-icon-rules.json`;
- генерация `target/generated-resources/com/filemanager/styles/final_style.css`.
