package com.example.shoesapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Service.initStage(stage);

        URL iconUrl = HelloApplication.class.getResource("/images/Чудо Обувь.png");
        if (iconUrl == null) {
            iconUrl = HelloApplication.class.getResource("/images/placeholder.png");
        }
        if (iconUrl != null) {
            stage.getIcons().add(new Image(iconUrl.toExternalForm()));
        }

        URL fxmlUrl = HelloApplication.class.getResource("fxml/SignIn.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = HelloApplication.class.getResource("/fxml/SignIn.fxml");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Авторизация");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
