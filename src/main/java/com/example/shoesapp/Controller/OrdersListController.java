package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Model.OrderItem;
import com.example.shoesapp.Model.SizeOption;
import com.example.shoesapp.Service;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Text;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrdersListController {

    @FXML
    private TableView<Order> ordersTable;
    @FXML
    private TableColumn<Order, String> colOrderId;
    @FXML
    private TableColumn<Order, String> colOrderDate;
    @FXML
    private TableColumn<Order, String> colClient;
    @FXML
    private TableColumn<Order, String> colItemsCount;
    @FXML
    private TableColumn<Order, String> colTotal;

    @FXML
    private TableView<OrderItem> itemsTable;
    @FXML
    private TableColumn<OrderItem, String> colPosition;
    @FXML
    private TableColumn<OrderItem, String> colSize;
    @FXML
    private TableColumn<OrderItem, String> colQuantity;
    @FXML
    private TableColumn<OrderItem, String> colPrice;
    @FXML
    private TableColumn<OrderItem, String> colSum;

    @FXML
    private DatePicker datePicker;
    @FXML
    private Label lblOrderTotal;
    @FXML
    private Text txtFIO;
    @FXML
    private Text txtRole;
    @FXML
    private Button btnAddPosition;
    @FXML
    private Button btnDeletePosition;
    @FXML
    private Button btnSaveDate;
    @FXML
    private Button btnDeleteOrder;

    @FXML
    private Button btnAddOrder;

    private final DBHandler dbHandler = new DBHandler();
    private Order selectedOrder;
    private boolean suppressSelectionHandling;

    @FXML
    public void initialize() {
        if (Service.user == null || !Service.user.isManagerOrAdmin()) {
            Service.showWarning("Раздел заказов доступен только менеджеру и администратору.");
            Service.goBack();
            return;
        }

        txtFIO.setText(Service.user.getFullName());
        txtRole.setText("Роль: " + Service.user.getRoleName());

        setupTables();
        configureRoleAccess();

        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (suppressSelectionHandling) {
                return;
            }
            selectedOrder = newVal;
            if (newVal == null) {
                itemsTable.getItems().clear();
                lblOrderTotal.setText("Итого по заказу: 0.00 руб.");
                datePicker.setValue(null);
            } else {
                datePicker.setValue(newVal.getOrderDate());
                loadOrderItems(newVal.getOrderId());
            }
        });

        loadOrders(Service.editingOrder == null ? -1 : Service.editingOrder.getOrderId());
    }

    private void setupTables() {
        colOrderId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getOrderId())));
        colOrderDate.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getOrderDate())));
        colClient.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClientName()));
        colItemsCount.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getItemsCount())));
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getTotal())));

        colPosition.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPositionLabel()));
        colSize.setCellValueFactory(data -> new SimpleStringProperty(SizeOption.formatSize(data.getValue().getSizeValue())));
        colQuantity.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getQuantity())));
        colPrice.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getUnitPrice())));
        colSum.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getLineTotal())));
    }

    private void configureRoleAccess() {
        boolean isAdmin = Service.user.isAdmin();
        datePicker.setDisable(!isAdmin);
        btnSaveDate.setVisible(isAdmin);
        btnSaveDate.setManaged(isAdmin);
        btnDeletePosition.setVisible(isAdmin);
        btnDeletePosition.setManaged(isAdmin);
        btnAddPosition.setVisible(isAdmin);
        btnAddPosition.setManaged(isAdmin);
        btnAddOrder.setVisible(isAdmin);
        btnAddOrder.setManaged(isAdmin);
        btnDeleteOrder.setVisible(isAdmin);
        btnDeleteOrder.setManaged(isAdmin);
    }

    private void loadOrders(int orderIdToSelect) {
        try {
            List<Order> orders = dbHandler.getOrders(Service.user);
            suppressSelectionHandling = true;
            ordersTable.setItems(FXCollections.observableArrayList(orders));
            suppressSelectionHandling = false;

            Order toSelect = null;
            if (orderIdToSelect > 0) {
                for (Order order : orders) {
                    if (order.getOrderId() == orderIdToSelect) {
                        toSelect = order;
                        break;
                    }
                }
            }
            if (toSelect == null && !orders.isEmpty()) {
                toSelect = orders.get(0);
            }

            if (toSelect == null) {
                selectedOrder = null;
                ordersTable.getSelectionModel().clearSelection();
                itemsTable.getItems().clear();
                lblOrderTotal.setText("Итого по заказу: 0.00 руб.");
                datePicker.setValue(null);
                return;
            }

            ordersTable.getSelectionModel().select(toSelect);
            selectedOrder = toSelect;
            datePicker.setValue(toSelect.getOrderDate());
            loadOrderItems(toSelect.getOrderId());
        } catch (SQLException e) {
            suppressSelectionHandling = false;
            Service.showError("Не удалось загрузить список заказов." + e.getMessage());
        }
    }

    private void loadOrderItems(int orderId) {
        try {
            List<OrderItem> items = dbHandler.getOrderItems(orderId);
            itemsTable.setItems(FXCollections.observableArrayList(items));
            double total = 0;
            for (OrderItem item : items) {
                total += item.getLineTotal();
            }
            lblOrderTotal.setText(String.format("Итого по заказу: %.2f руб.", total));
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить состав заказа." + e.getMessage());
        }
    }

    @FXML
    private void onAddOrder() {
        if (!Service.user.isAdmin()) {
            Service.showWarning("Добавлять заказы может только администратор.");
            return;
        }
        Service.editingOrder = null;
        Service.draftOrder.clear();
        Service.selectedProduct = null;
        Service.returnToOrdersList = false;
        Service.navigate("AddEditOrder.fxml", "Оформление заказа");
    }

    @FXML
    private void onAddPosition() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            Service.showWarning("Заказ не выбран.");
            return;
        }
        if (!Service.user.isAdmin()) {
            Service.showWarning("Добавлять позиции в существующий заказ может только администратор.");
            return;
        }
        Service.editingOrder = order;
        Service.selectedProduct = null;
        Service.returnToOrdersList = true;
        Service.navigate("ProductsList.fxml", "Каталог товаров для добавления в заказ");
    }

    @FXML
    private void onDeleteOrder() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            Service.showWarning("Заказ не выбран.");
            return;
        }
        if (!Service.user.isAdmin()) {
            Service.showWarning("Удалять заказы может только администратор.");
            return;
        }
        if (!Service.confirm("Удаление заказа", "Удалить заказ №" + order.getOrderId() + "?\nВсе позиции заказа будут удалены, а товар возвращён на склад.")) {
            return;
        }
        try {
            dbHandler.deleteOrder(order.getOrderId());
            Service.showInfo("Заказ №" + order.getOrderId() + " удалён.");
            selectedOrder = null;
            Service.editingOrder = null;
            loadOrders(-1);
        } catch (SQLException e) {
            Service.showError("Не удалось удалить заказ." + e.getMessage());
        }
    }

    @FXML
    private void onDeletePosition() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        OrderItem item = itemsTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            Service.showWarning("Заказ не выбран.");
            return;
        }
        if (item == null) {
            Service.showWarning("Позиция не выбрана.");
            return;
        }
        if (!Service.user.isAdmin()) {
            Service.showWarning("Удалять позиции заказа может только администратор.");
            return;
        }
        if (!Service.confirm("Удаление позиции", "Удалить выбранную позицию из заказа №" + order.getOrderId() + "?\nТовар будет возвращён на склад.")) {
            return;
        }
        try {
            dbHandler.deleteOrderItem(order.getOrderId(), item.getOrderItemId());
            Service.showInfo("Позиция удалена из заказа №" + order.getOrderId() + ".");
            loadOrders(order.getOrderId());
        } catch (SQLException e) {
            Service.showError("Не удалось удалить позицию." + e.getMessage());
        }
    }

    @FXML
    private void onSaveDate() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            Service.showWarning("Заказ не выбран.");
            return;
        }
        if (!Service.user.isAdmin()) {
            Service.showWarning("Изменять дату заказа может только администратор.");
            return;
        }
        LocalDate date = datePicker.getValue();
        if (date == null) {
            Service.showWarning("Дата заказа не указана.");
            return;
        }
        try {
            dbHandler.updateOrderDate(order.getOrderId(), date);
            Service.showInfo("Дата заказа №" + order.getOrderId() + " обновлена.");
            loadOrders(order.getOrderId());
        } catch (SQLException e) {
            Service.showError("Не удалось изменить дату заказа." + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        Service.returnToOrdersList = false;
        Service.editingOrder = null;
        Service.navigate("ProductsList.fxml", "Каталог обуви");
    }
}