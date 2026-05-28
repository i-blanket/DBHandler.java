//package Controller;

package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.User;
import com.example.shoesapp.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SignInController {

    Service service = new Service();
    DBHandler dbHandler = new DBHandler();

    @FXML
    public Button btnGuest;

    @FXML
    public Button btnEnter;

    @FXML
    public TextField txtLogin;

    @FXML
    public PasswordField txtPassword;

    public void btnGuestClick() throws IOException {
        Service.user = null;
        service.loadScene("ProductsList.fxml", "Список товаров");
        btnGuest.getScene().getWindow().hide();
    }

    public void btnEnterClick() throws IOException, SQLException {
        String login = txtLogin.getText().trim();
        String password = txtPassword.getText().trim();

        if (login.isEmpty()) {
            service.showAlert("Предупреждение", "Заполните поле логина", 0);
            return;
        }

        if (password.isEmpty()) {
            service.showAlert("Предупреждение", "Заполните поле пароля", 0);
            return;
        }

        dbHandler.DBConnection();

        String query = String.format(
                "select full_name, role " +
                        "from users as u " +
                        "inner join user_roles as ur on u.worker_role = ur.id " +
                        "where login = '%s' and password = '%s'",
                login, password
        );

        ResultSet rs = dbHandler.executeQuery(query);

        if (rs != null && rs.next()) {
            String fullName = rs.getString("full_name");
            String role = rs.getString("role");

            User user = new User(fullName, role);
            Service.user = user;

            service.loadScene("ProductsList.fxml", "Список товаров");
            btnEnter.getScene().getWindow().hide();
        } else {
            service.showAlert("Ошибка", "Логин или пароль неверный", 1);
        }
    }
}
