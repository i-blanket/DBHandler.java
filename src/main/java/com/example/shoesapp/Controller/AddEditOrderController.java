package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class AddEditOrderController {
    @FXML
    private TextField orderArticleField;

    @FXML
    private TextField orderNumberField;

    @FXML
    private ComboBox<String> clientComboBox;

    @FXML
    private ComboBox<String> pickUpPointComboBox;

    @FXML
    private ComboBox<String> productComboBox;

    @FXML
    private TextField quantityField;

    @FXML
    private DatePicker orderDatePicker;

    @FXML
    private DatePicker deliveryDatePicker;

    @FXML
    private TextField codeField;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private Button btnBackOrders;

    DBHandler dbHandler = new DBHandler();
    Service service = new Service();
    Order order = Service.order;

    public void initialize() throws SQLException, ClassNotFoundException {
        loadClients();
        loadPickUpPoints();
        loadProducts();
        loadStatuses();

        // добавлено не из практики
        productComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String article = getArticleFromCombo(newVal);
                orderArticleField.setText(article);
            } else {
                orderArticleField.clear();
            }
        });//

        if (order != null) {
            fillFormForEdit();
        } else {
            orderDatePicker.setValue(LocalDate.now());
            statusComboBox.setValue("Новый");
        }
    }

    private void loadClients() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();

        String query = "SELECT id, full_name FROM users ORDER BY id";
        ResultSet rs = dbHandler.executeQuery(query);

        while (rs.next()) {
            int id = rs.getInt("id");
            String fullName = rs.getString("full_name");
            clientComboBox.getItems().add(id + " | " + fullName);
        }

        rs.close();
    }

    private void loadPickUpPoints() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();

        String query = "SELECT \"index\", city, street, building_number FROM pick_up_points ORDER BY \"index\"";
        ResultSet rs = dbHandler.executeQuery(query);

        while (rs.next()) {
            int id = rs.getInt("index");
            String city = rs.getString("city");
            String street = rs.getString("street");
            int building = rs.getInt("building_number");

            pickUpPointComboBox.getItems().add(id + " | " + city + ", " + street + ", " + building);
        }

        rs.close();
    }

    private void loadProducts() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();

        String query = """
            SELECT p.article, pn.name
            FROM products AS p
            INNER JOIN product_names AS pn ON p.product_name = pn.id
            ORDER BY p.article
            """;

        ResultSet rs = dbHandler.executeQuery(query);

        while (rs.next()) {
            String article = rs.getString("article");
            String name = rs.getString("name");
            productComboBox.getItems().add(article + " | " + name);
        }

        rs.close();
    }

    private void loadStatuses() {
        statusComboBox.getItems().addAll(
                "Новый",
                "Завершен"
        );
    }

    private int getIdFromCombo(String value) {
        return Integer.parseInt(value.split(" \\| ")[0]);
    }

    private String getArticleFromCombo(String value) {
        return value.split(" \\| ")[0];
    }

    private void fillFormForEdit() {
        orderNumberField.setText(String.valueOf(order.getOrderNumber()));
        orderNumberField.setDisable(true);

        orderArticleField.setText(order.getOrderArticle()); //
        orderArticleField.setDisable(true); //

        quantityField.setText(String.valueOf(order.getProductQuantity()));
        codeField.setText(String.valueOf(order.getCodeToReceive()));
        statusComboBox.setValue(order.getOrderStatus());

        orderDatePicker.setValue(LocalDate.parse(order.getOrderDate()));
        deliveryDatePicker.setValue(LocalDate.parse(order.getDeliveryDate()));

        selectComboByPrefix(clientComboBox, String.valueOf(order.getClientId()));
        selectComboByPrefix(pickUpPointComboBox, String.valueOf(order.getPickUpAddressId()));
        selectComboByPrefix(productComboBox, order.getProductArticle());
    }

    private void selectComboByPrefix(ComboBox<String> comboBox, String prefix) {
        for (String item : comboBox.getItems()) {
            if (item.startsWith(prefix + " |")) {
                comboBox.setValue(item);
                break;
            }
        }
    }

    public void onSaveOrder(ActionEvent actionEvent)
            throws SQLException, ClassNotFoundException, IOException {

        String orderNumberText = orderNumberField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String codeText = codeField.getText().trim();

        if (orderNumberText.isEmpty() || quantityText.isEmpty() || codeText.isEmpty()
                || clientComboBox.getValue() == null
                || pickUpPointComboBox.getValue() == null
                || productComboBox.getValue() == null
                || orderDatePicker.getValue() == null
                || deliveryDatePicker.getValue() == null
                || statusComboBox.getValue() == null) {
            service.showAlert("Предупреждение", "Заполните все поля", 0);
            return;
        }

        int orderNumber = Integer.parseInt(orderNumberText);
        int quantity = Integer.parseInt(quantityText);
        int code = Integer.parseInt(codeText);
        int clientId = getIdFromCombo(clientComboBox.getValue());
        int pickUpId = getIdFromCombo(pickUpPointComboBox.getValue());
        String productArticle = getArticleFromCombo(productComboBox.getValue());
        String orderDate = orderDatePicker.getValue().toString();
        String deliveryDate = deliveryDatePicker.getValue().toString();
        String status = statusComboBox.getValue();

        dbHandler.DBConnection();

        boolean isSuccess;

        if (order == null) {
            isSuccess = addOrder(orderNumber, productArticle, orderDate, deliveryDate,
                    pickUpId, clientId, code, status, quantity);
        } else {
            isSuccess = updateOrder(orderNumber, productArticle, orderDate, deliveryDate,
                    pickUpId, clientId, code, status, quantity);
        }

        if (isSuccess) {
            Service.order = null;
            service.loadScene("OrdersList.fxml", "Список заказов");
            btnBackOrders.getScene().getWindow().hide();
        }
    }

    private boolean addOrder(int orderNumber, String productArticle, String orderDate,
                             String deliveryDate, int pickUpId, int clientId,
                             int code, String status, int quantity) throws SQLException, ClassNotFoundException {

        String insertOrder = String.format("""
            INSERT INTO orders
            (order_number, order_article, order_date, delivery_date,
             pick_up_address, client, code_to_receive, order_status)
            VALUES (%s, '%s', '%s', '%s', %s, %s, %s, '%s');
            """, orderNumber, productArticle, orderDate, deliveryDate,
                pickUpId, clientId, code, status);

        int countOrder = dbHandler.executeUpdate(insertOrder);

        /*String insertProductOrder = String.format("""
            INSERT INTO products_orders
            (product, product_quantity, "order")
            VALUES ('%s', %s, %s);
            """, productArticle, quantity, orderNumber);*/

        // Перед INSERT в products_orders получаем следующий ID
        String getMaxIdQuery = "SELECT COALESCE(MAX(id), 0) + 1 FROM products_orders";
        ResultSet rsMaxId = dbHandler.executeQuery(getMaxIdQuery);
        int nextId = 1;
        if (rsMaxId.next()) {
            nextId = rsMaxId.getInt(1);
        }
        rsMaxId.close();

        // Теперь используем nextId в INSERT
        String insertProductOrder = String.format("""
            INSERT INTO products_orders
            (id, product, product_quantity, "order")
            VALUES (%d, '%s', %s, %s);
            """, nextId, productArticle, quantity, orderNumber);

        int countProductOrder = dbHandler.executeUpdate(insertProductOrder);

        if (countOrder > 0 && countProductOrder > 0) {
            service.showAlert("Информация", "Заказ добавлен", 2);
            return true;
        } else {
            service.showAlert("Ошибка", "Заказ не добавлен", 1);
            return false;
        }
    }

    private boolean updateOrder(int orderNumber, String productArticle, String orderDate,
                                String deliveryDate, int pickUpId, int clientId,
                                int code, String status, int quantity) throws SQLException, ClassNotFoundException {

        String updateOrder = String.format("""
            UPDATE orders
            SET order_article='%s', order_date='%s', delivery_date='%s',
                pick_up_address=%s, client=%s, code_to_receive=%s, order_status='%s'
            WHERE order_number=%s;
            """, productArticle, orderDate, deliveryDate,
                pickUpId, clientId, code, status, orderNumber);

        int countOrder = dbHandler.executeUpdate(updateOrder);

        String deleteOldProducts = String.format(
                "DELETE FROM products_orders WHERE \"order\"=%s;",
                orderNumber
        );
        dbHandler.executeUpdate(deleteOldProducts);

        String insertNewProduct = String.format("""
            INSERT INTO products_orders
            (product, product_quantity, "order")
            VALUES ('%s', %s, %s);
            """, productArticle, quantity, orderNumber);

        int countProductOrder = dbHandler.executeUpdate(insertNewProduct);

        if (countOrder > 0 && countProductOrder > 0) {
            service.showAlert("Информация", "Заказ изменен", 2);
            return true;
        } else {
            service.showAlert("Ошибка", "Заказ не изменен", 1);
            return false;
        }
    }

    public void btnBackOrdersClick(ActionEvent actionEvent) throws IOException {
        Service.order = null;
        service.loadScene("OrdersList.fxml", "Список заказов");
        btnBackOrders.getScene().getWindow().hide();
    }
}
