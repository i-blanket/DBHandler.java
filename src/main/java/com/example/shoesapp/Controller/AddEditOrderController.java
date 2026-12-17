package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.OrderItem;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Model.SizeOption;
import com.example.shoesapp.Model.User;
import com.example.shoesapp.Service;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.sql.SQLException;
import java.util.List;

public class AddEditOrderController {

    @FXML
    private ComboBox<Product> productCombo;

    @FXML
    private ComboBox<SizeOption> sizeCombo;

    @FXML
    private TextField quantityField;

    @FXML
    private TableView<OrderItem> itemsTable;

    @FXML
    private TableColumn<OrderItem, String> colProduct;

    @FXML
    private TableColumn<OrderItem, String> colSize;

    @FXML
    private TableColumn<OrderItem, String> colQuantity;

    @FXML
    private TableColumn<OrderItem, String> colPrice;

    @FXML
    private TableColumn<OrderItem, String> colSum;

    @FXML
    private Label totalLabel;

    @FXML
    private Text txtFIO;

    @FXML
    private Text txtRole;

    @FXML
    private ComboBox<User> clientCombo;

    @FXML
    private Label clientLabel;

    @FXML
    private Button btnAddFromCatalog;

    private final DBHandler dbHandler = new DBHandler();

    @FXML
    public void initialize() {
        if (Service.user == null) {
            Service.showWarning("Для оформления заказа необходимо авторизоваться.");
            Service.goBack();
            return;
        }
        // Менеджер и администратор могут оформлять заказ для клиента.

        txtFIO.setText(Service.user.getFullName());
        txtRole.setText("Роль: " + Service.user.getRoleName());

        setupTable();
        setupClientSelection();
        loadProducts();
        refreshItems();
        updateTotal();

        quantityField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            String next = change.getControlNewText();
            if (next.matches("\\d{0,6}")) {
                return change;
            }
            Service.showWarning("Поле \"Количество\" принимает только целое число.\nПример: 1, 2, 5.");
            return null;
        }));

        productCombo.setOnAction(event -> {
            Product selected = productCombo.getValue();
            loadSizes(selected);
        });
    }

    private void setupClientSelection() {
        boolean managerMode = Service.user.isManagerOrAdmin();
        clientLabel.setVisible(managerMode);
        clientLabel.setManaged(managerMode);
        clientCombo.setVisible(managerMode);
        clientCombo.setManaged(managerMode);
        if (!managerMode) {
            return;
        }
        try {
            List<User> users = dbHandler.getUsers();
            clientCombo.setItems(FXCollections.observableArrayList(users));
            for (User u : users) {
                if (u.getUserId() == Service.user.getUserId()) {
                    clientCombo.setValue(u);
                    break;
                }
            }
            if (clientCombo.getValue() == null && !users.isEmpty()) {
                clientCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить список клиентов.\n" + e.getMessage());
        }
    }

    private void setupTable() {
        colProduct.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPositionLabel()));
        colSize.setCellValueFactory(data ->
                new SimpleStringProperty(SizeOption.formatSize(data.getValue().getSizeValue())));
        colQuantity.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getQuantity())));
        colPrice.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.2f", data.getValue().getUnitPrice())));
        colSum.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.2f", data.getValue().getLineTotal())));
    }

    private void loadProducts() {
        try {
            List<Product> products = dbHandler.getProducts();
            productCombo.getItems().setAll(products);
            if (Service.selectedProduct != null) {
                for (Product p : products) {
                    if (p.getProductId() == Service.selectedProduct.getProductId()) {
                        productCombo.setValue(p);
                        loadSizes(p);
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить список товаров.\n" + e.getMessage());
        }
    }

    private void loadSizes(Product product) {
        sizeCombo.getItems().clear();
        if (product == null) {
            return;
        }
        try {
            List<SizeOption> sizes = dbHandler.getSizes(product.getProductId());
            sizes.removeIf(s -> s.getQuantity() <= 0);
            sizeCombo.getItems().setAll(sizes);
            if (sizes.isEmpty()) {
                Service.showWarning("Товар \"" + product.getProductName() + "\" недоступен на складе.");
            } else {
                sizeCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить размеры товара.\n" + e.getMessage());
        }
    }

    @FXML
    private void onAddItem() {
        Product product = productCombo.getValue();
        SizeOption size = sizeCombo.getValue();

        if (product == null) {
            Service.showWarning("Товар не выбран.");
            return;
        }
        if (size == null) {
            Service.showWarning("Размер не выбран.");
            return;
        }

        String quantityText = quantityField.getText() == null ? "" : quantityField.getText().trim();
        if (quantityText.isEmpty()) {
            Service.showWarning("Укажите количество товара.");
            quantityField.requestFocus();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            Service.showError("Количество должно быть целым положительным числом.");
            quantityField.requestFocus();
            return;
        }

        if (quantity <= 0) {
            Service.showWarning("Количество должно быть больше нуля.");
            quantityField.requestFocus();
            return;
        }

        if (quantity > size.getQuantity()) {
            Service.showWarning("Недостаточно товара на складе.\nДля размера " + SizeOption.formatSize(size.getSizeValue())
                    + " доступно " + size.getQuantity() + " шт.");
            quantityField.requestFocus();
            return;
        }

        addOrMergeItem(product, size, quantity);
        quantityField.clear();
        refreshItems();
        updateTotal();
    }

    private void addOrMergeItem(Product product, SizeOption size, int quantity) {
        for (OrderItem existing : Service.draftOrder) {
            if (existing.getStockItemId() == size.getStockItemId()) {
                int newQuantity = existing.getQuantity() + quantity;
                if (newQuantity > size.getQuantity()) {
                    Service.showWarning("Суммарное количество превышает остаток на складе (" + size.getQuantity() + " шт.).");
                    return;
                }
                existing.setQuantity(newQuantity);
                return;
            }
        }
        Service.draftOrder.add(new OrderItem(
                size.getStockItemId(),
                product.getProductName(),
                product.getManufacturerName(),
                size.getSizeValue(),
                quantity,
                product.getFinalPrice()));
    }

    @FXML
    private void onRemoveItem() {
        OrderItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Service.showWarning("Позиция не выбрана.");
            return;
        }
        Service.draftOrder.remove(selected);
        refreshItems();
        updateTotal();
    }

    @FXML
    private void onClear() {
        if (Service.draftOrder.isEmpty()) {
            return;
        }
        if (!Service.confirm("Очистить заказ", "Удалить все позиции из текущего заказа? Это действие нельзя отменить.")) {
            return;
        }
        Service.draftOrder.clear();
        refreshItems();
        updateTotal();
    }

    @FXML
    private void onAddFromCatalog() {
        Service.returnToOrdersList = false;
        Service.navigate("ProductsList.fxml", "Каталог обуви");
    }

    @FXML
    private void onSaveOrder() {
        if (Service.draftOrder.isEmpty()) {
            Service.showWarning("Заказ пуст. Добавьте хотя бы одну позицию перед сохранением.");
            return;
        }

        User client = Service.user;
        if (Service.user.isManagerOrAdmin()) {
            client = clientCombo.getValue();
            if (client == null) {
                Service.showWarning("Клиент не выбран.");
                return;
            }
        }

        if (!Service.confirm("Подтверждение заказа",
                "Подтвердить оформление заказа.\nПосле подтверждения заказ будет сохранён, а остатки товара будут уменьшены.")) {
            return;
        }

        try {
            int orderId = dbHandler.createOrder(client.getUserId(), Service.draftOrder);
            Service.draftOrder.clear();
            Service.selectedProduct = null;
            Service.editingOrder = null;
            Service.returnToOrdersList = false;
            Service.showInfo("Заказ №" + orderId + " успешно оформлен.");
            if (Service.user.isManagerOrAdmin()) {
                Service.navigateRoot("OrdersList.fxml", "Список заказов");
            } else {
                Service.navigateRoot("ProductsList.fxml", "Каталог обуви");
            }
        } catch (SQLException e) {
            Service.showError("Не удалось сохранить заказ.\nПроверьте, хватает ли товара на складе.\n" + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        Service.goBack();
    }

    private void refreshItems() {
        itemsTable.setItems(FXCollections.observableArrayList(Service.draftOrder));
    }

    private void updateTotal() {
        double total = 0;
        for (OrderItem item : Service.draftOrder) {
            total += item.getLineTotal();
        }
        totalLabel.setText(String.format("Итого: %.2f руб.", total));
    }
}
