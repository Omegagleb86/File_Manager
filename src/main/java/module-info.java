module com.filemanager {
    requires java.desktop;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    opens com.filemanager.controller to javafx.fxml;
    opens com.filemanager.model to javafx.base;

    exports com.filemanager;
}
