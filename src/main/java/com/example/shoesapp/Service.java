package com.example.shoesapp;

import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Model.OrderItem;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class Service {

    public static User user;

    public static final List<OrderItem> draftOrder = new ArrayList<>();

    public static Product selectedProduct;

    public static Order editingOrder;

    public static boolean returnToOrdersList;

    private static Stage stage;
    private static String currentFxml;
    private static String currentTitle;
    private static final Deque<String[]> history = new ArrayDeque<>();

    private Service() {
    }

    public static void initStage(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void navigate(String fxml, String title) {
        String previousFxml = currentFxml;
        String previousTitle = currentTitle;
        if (loadScene(fxml, title) && previousFxml != null) {
            history.push(new String[]{previousFxml, previousTitle});
        }
    }

    public static void navigateRoot(String fxml, String title) {
        history.clear();
        currentFxml = null;
        currentTitle = null;
        loadScene(fxml, title);
    }

    public static boolean canGoBack() {
        return !history.isEmpty();
    }

    public static void goBack() {
        if (history.isEmpty()) {
            navigateRoot("SignIn.fxml", "Авторизация");
            return;
        }
        String[] previous = history.pop();
        loadScene(previous[0], previous[1]);
    }

    private static boolean loadScene(String fxml, String title) {
        URL resource = HelloApplication.class.getResource("fxml/" + fxml);
        if (resource == null) {
            resource = HelloApplication.class.getResource("/fxml/" + fxml);
        }
        if (resource == null) {
            showError("Не найден файл формы " + fxml + ".");
            return false;
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            stage.setScene(new Scene(root, 1200, 800));
            stage.setTitle(title);
            stage.show();
            currentFxml = fxml;
            currentTitle = title;
            return true;
        } catch (Exception e) {
            showError("Не удалось открыть окно \"" + title + "\".\n" + e.getMessage());
            return false;
        }
    }

    public static void showInfo(String text) {
        show(Alert.AlertType.INFORMATION, "Информация", text);
    }

    public static void showWarning(String text) {
        show(Alert.AlertType.WARNING, "Предупреждение", text);
    }

    public static void showError(String text) {
        show(Alert.AlertType.ERROR, "Ошибка", text);
    }

    private static void show(Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        if (stage != null) {
            alert.initOwner(stage);
        }
        alert.showAndWait();
    }

    public static boolean confirm(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        if (stage != null) {
            alert.initOwner(stage);
        }
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static Image loadProductImage(String imageName) {
        if (imageName != null && !imageName.isBlank()) {
            try {
                URL direct = HelloApplication.class.getResource("/images/" + imageName);
                if (direct != null) {
                    return new Image(direct.toExternalForm(), 0, 0, true, true);
                }

                String baseName = imageName;
                int slash = Math.max(baseName.lastIndexOf('/'), baseName.lastIndexOf('\\'));
                if (slash >= 0 && slash + 1 < baseName.length()) {
                    baseName = baseName.substring(slash + 1);
                }

                URL byBaseName = HelloApplication.class.getResource("/images/" + baseName);
                if (byBaseName != null) {
                    return new Image(byBaseName.toExternalForm(), 0, 0, true, true);
                }

                File directFile = new File(imageName);
                if (directFile.exists()) {
                    return new Image(directFile.toURI().toString(), 0, 0, true, true);
                }

                File baseNameFile = new File(baseName);
                if (baseNameFile.exists()) {
                    return new Image(baseNameFile.toURI().toString(), 0, 0, true, true);
                }

                File demoExamFile = new File("D:/Демоэкзамен/Images/" + baseName);
                if (demoExamFile.exists()) {
                    return new Image(demoExamFile.toURI().toString(), 0, 0, true, true);
                }

                File importFile = new File("D:/import/Images/" + baseName);
                if (importFile.exists()) {
                    return new Image(importFile.toURI().toString(), 0, 0, true, true);
                }
            } catch (Exception ignored) {
            }
        }
        return loadPlaceholderImage();
    }

    private static Image loadPlaceholderImage() {
        URL placeholder = HelloApplication.class.getResource("/images/placeholder.png");
        if (placeholder != null) {
            return new Image(placeholder.toExternalForm(), 0, 0, true, true);
        }
        return null;
    }

    public static void logoutToSignIn() {
        user = null;
        selectedProduct = null;
        editingOrder = null;
        returnToOrdersList = false;
        draftOrder.clear();
        navigateRoot("SignIn.fxml", "Авторизация");
    }
}
