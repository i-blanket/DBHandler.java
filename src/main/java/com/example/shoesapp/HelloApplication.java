package com.example.shoesapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        /*
        try {
            DBHandler dbHandler = new DBHandler();
            dbHandler.DBConnection();
            System.out.println("Подключение к базе данных успешно установлено");
        } catch (SQLException e) {
            System.err.println("Не удалось подключиться к базе данных");
            System.err.println("Причина: " + e.getMessage());
            e.printStackTrace();

            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Ошибка базы данных");
            alert.setHeaderText(null);
            alert.setContentText("Не удалось подключиться\n" + e.getMessage());
            alert.showAndWait();

            System.exit(1);
        }
        */

        URL resource = HelloApplication.class.getResource("fxml/SignIn.fxml");
        if (resource == null) {
            System.out.println("Файл SignIn.fxml не найден");
        } else {
            System.out.println("Файл найден: " + resource.getPath());
            FXMLLoader fxmlLoader = new FXMLLoader(resource);
            //
            Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
            stage.setTitle("Авторизация");
            stage.setScene(scene);
            stage.show();
        }


        //FXMLLoader fxmlLoader = new FXMLLoader(getClass().getClassLoader().getResource("fxml/SignIn.fxml"));
        //Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
        //stage.setTitle("Авторизация");
        //stage.setScene(scene);
        //stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}