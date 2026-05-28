package com.example.shoesapp;

import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class Service {

    public static User user;
    public static Product product;
    public static Order order;

    public void loadScene(String fxml, String title) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("fxml/" + fxml));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

    public void showAlert(String title, String text, int type) {
        Alert alert;
        if (type == 0) {
            alert = new Alert(Alert.AlertType.WARNING);
        } else if (type == 1) {
            alert = new Alert(Alert.AlertType.ERROR);
        } else {
            alert = new Alert(Alert.AlertType.INFORMATION);
        }
        alert.setTitle(title);
        alert.setContentText(text);
        alert.showAndWait();
    }

}