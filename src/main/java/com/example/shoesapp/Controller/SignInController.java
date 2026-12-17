package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.User;
import com.example.shoesapp.Service;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class SignInController {

    @FXML
    private TextField txtLogin;

    private final DBHandler dbHandler = new DBHandler();

    @FXML
    private void btnEnterClick() {
        String login = txtLogin == null ? "" : txtLogin.getText().trim();

        if (login.isEmpty()) {
            Service.showWarning("Введите логин.");
            txtLogin.requestFocus();
            return;
        }

        try {
            User found = dbHandler.authenticate(login);
            if (found == null) {
                Service.showError("Пользователь с логином \"" + login + "\" не найден.");
                txtLogin.requestFocus();
                return;
            }

            Service.user = found;
            Service.draftOrder.clear();
            Service.selectedProduct = null;
            Service.editingOrder = null;
            Service.returnToOrdersList = false;
            Service.navigateRoot("ProductsList.fxml", "Каталог обуви");
        } catch (SQLException e) {
            Service.showError("Не удалось выполнить вход.\nПроверьте подключение к базе данных.\n" + e.getMessage());
        }
    }

    @FXML
    private void btnGuestClick() {
        Service.user = null;
        Service.draftOrder.clear();
        Service.selectedProduct = null;
        Service.editingOrder = null;
        Service.returnToOrdersList = false;
        Service.navigateRoot("ProductsList.fxml", "Каталог обуви");
    }
}
