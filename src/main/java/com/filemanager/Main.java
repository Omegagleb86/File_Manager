package com.filemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

    private static final String[] APP_ICONS = {
            "/com/filemanager/images/app/icon-project_16px.png",
            "/com/filemanager/images/app/icon-project_32px.png",
            "/com/filemanager/images/app/icon-project_48px.png",
            "/com/filemanager/images/app/icon-project_64px.png"
    };

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/filemanager/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 720);

        scene.getStylesheets().add(
                Main.class.getResource("/com/filemanager/styles/final_style.css").toExternalForm()
        );

        stage.setTitle("Файловый менеджер");
        applyApplicationIcons(stage);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void applyApplicationIcons(Stage stage) {
        for (String iconPath : APP_ICONS) {
            var iconResource = Main.class.getResourceAsStream(iconPath);
            if (iconResource != null) {
                stage.getIcons().add(new Image(iconResource));
            }
        }
    }
}
