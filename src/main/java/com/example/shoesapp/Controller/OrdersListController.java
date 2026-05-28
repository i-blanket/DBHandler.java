package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.HelloApplication;
import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static com.example.shoesapp.Service.order;

public class OrdersListController {
    @FXML
    private Button btnBackProducts;

    @FXML
    private Button btnAddOrder;

    @FXML
    private ListView<Node> ordersListView;

    @FXML
    private Text txtFIO;

    @FXML
    private Text txtRole;

    private final Service service = new Service();
    private final DBHandler dbHandler = new DBHandler();
    private final ArrayList<Order> orders = new ArrayList<>();

    public void initialize() throws SQLException, ClassNotFoundException, IOException {
        if (Service.user != null) {
            txtFIO.setText(Service.user.getFullName());
            txtRole.setText(Service.user.getRole());

            if (!Service.user.getRole().equals("Администратор")) {
                btnAddOrder.setVisible(false);
                btnAddOrder.setManaged(false);
            }
        } else {
            txtFIO.setText("");
            txtRole.setText("Гость");
            btnAddOrder.setVisible(false);
            btnAddOrder.setManaged(false);
        }

        loadOrders();
        loadOrdersInLV();
    }

    public void btnBackProductsClick(ActionEvent actionEvent) throws IOException {
        service.loadScene("ProductsList.fxml", "Список товаров");
        btnBackProducts.getScene().getWindow().hide();
    }

    // throws IOException добавлен не из практики
    public void btnAddOrderClick(ActionEvent actionEvent) throws IOException {
        /*service.showAlert("Информация",
                "Форма добавления заказа будет реализована в следующей практической работе.",
                2);*/
        System.out.println("Кнопка 'Заказы' нажата!");
        order = null;
        service.loadScene("AddEditOrder.fxml", "Добавление заказа");
        btnAddOrder.getScene().getWindow().hide();
    }

    private void loadOrders() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();

        String query = """
            SELECT
            o.order_number,
            o.order_article,
            o.order_status,
            o.order_date,
            o.delivery_date,
            o.pick_up_address,
            o.client,
            u.full_name,
            o.code_to_receive,
            po.product,
            po.product_quantity,
            pp.city,
            pp.street,
            pp.building_number
        FROM orders AS o
        INNER JOIN pick_up_points AS pp ON o.pick_up_address = pp."index"
        INNER JOIN users AS u ON o.client = u.id
        LEFT JOIN products_orders AS po ON po."order" = o.order_number
        ORDER BY o.order_number;
        """;

        ResultSet rs = dbHandler.executeQuery(query);
        createOrdersList(rs);
    }

    private void createOrdersList(ResultSet rs) throws SQLException {
        orders.clear();

        while (rs.next()) {
            int orderNumber = rs.getInt("order_number");
            String orderArticle = rs.getString("order_article");
            String orderStatus = rs.getString("order_status");
            //String orderDate = rs.getDate("order_date").toString();
            //String deliveryDate = rs.getDate("delivery_date").toString();
            String orderDate = rs.getString("order_date");
            String deliveryDate = rs.getString("delivery_date");

            int pickUpId = rs.getInt("pick_up_address");
            int clientId = rs.getInt("client");
            String clientName = rs.getString("full_name");
            int code = rs.getInt("code_to_receive");

            String productArticle = rs.getString("product");
            int productQuantity = rs.getInt("product_quantity");

            String address = rs.getString("city") + ", "
                    + rs.getString("street") + ", "
                    + rs.getInt("building_number");

            Order order = new Order(orderNumber, orderArticle, orderStatus,
                    orderDate, deliveryDate, address, pickUpId, clientId,
                    clientName, code, productArticle, productQuantity);

            orders.add(order);
        }

        rs.close();
    }

    private void loadOrdersInLV() throws IOException {
        ordersListView.getItems().clear();

        for (Order order : orders) {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    HelloApplication.class.getResource("fxml/OrderCard.fxml")
            );

            Node root = fxmlLoader.load();
            OrderCardController controller = fxmlLoader.getController();
            controller.setOrderCardData(order);
            ordersListView.getItems().add(root);
        }
    }

    public void handleOrdersListClick(MouseEvent mouseEvent) throws IOException {
        if (mouseEvent.getClickCount() > 1) {
            int index = ordersListView.getSelectionModel().getSelectedIndex();

            if (index >= 0) {
                Order selectedOrder = orders.get(index);
                order = selectedOrder;
                service.loadScene("AddEditOrder.fxml", "Редактирование заказа");
                ordersListView.getScene().getWindow().hide();
            }
        }
    }

    public void deleteOrderLV(ActionEvent actionEvent)
            throws SQLException, ClassNotFoundException, IOException {

        int selectedIndex = ordersListView.getSelectionModel().getSelectedIndex();

        if (selectedIndex < 0) {
            service.showAlert("Предупреждение", "Выберите заказ для удаления", 0);
            return;
        }

        Order selectedOrder = orders.get(selectedIndex);
        int orderNumber = selectedOrder.getOrderNumber();

        dbHandler.DBConnection();

        String deleteProductsOrders = String.format(
                "DELETE FROM products_orders WHERE \"order\"=%s;",
                orderNumber
        );
        dbHandler.executeUpdate(deleteProductsOrders);

        String deleteOrder = String.format(
                "DELETE FROM orders WHERE order_number=%s;",
                orderNumber
        );
        int count = dbHandler.executeUpdate(deleteOrder);

        if (count > 0) {
            service.showAlert("Информация", "Заказ удален", 2);
        } else {
            service.showAlert("Ошибка", "Заказ не удален", 1);
        }

        loadOrders();
        loadOrdersInLV();
    }
}
