package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Model.SizeOption;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductViewController {

    @FXML
    private ImageView imgProduct;

    @FXML
    private Label lblName;

    @FXML
    private Label lblManufacturer;

    @FXML
    private Label lblCategory;

    @FXML
    private Label lblPrice;

    @FXML
    private Label lblComposition;

    @FXML
    private Label lblDescription;

    @FXML
    private Label lblSizeRange;

    @FXML
    private Label lblStockHint;

    @FXML
    private TableView<SizeOption> sizesTable;

    @FXML
    private TableColumn<SizeOption, String> colSize;

    @FXML
    private TableColumn<SizeOption, String> colAvailable;

    @FXML
    private ComboBox<SizeOption> sizeCombo;

    @FXML
    private TextField quantityField;

    @FXML
    private Text txtFIO;

    @FXML
    private Text txtRole;

    @FXML
    private Button btnAddToOrder;

    @FXML
    private Button btnGoToOrder;

    @FXML
    private Button btnCancel;

    private final DBHandler dbHandler = new DBHandler();
    private Product product;
    private List<SizeOption> allSizes = new ArrayList<>();
    private List<SizeOption> availableSizes = new ArrayList<>();

    @FXML
    public void initialize() {
        if (Service.user == null) {
            Service.showWarning("Для просмотра товара необходимо авторизоваться.");
            javafx.application.Platform.runLater(Service::goBack);
            return;
        }

        txtFIO.setText(Service.user.getFullName());
        txtRole.setText("Роль: " + Service.user.getRoleName());

        product = Service.selectedProduct;
        if (product == null) {
            Service.showError("Не выбран товар для просмотра.");
            javafx.application.Platform.runLater(Service::goBack);
            return;
        }

        setupTable();
        quantityField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            String next = change.getControlNewText();
            if (next.matches("\\d{0,6}")) {
                return change;
            }
            Service.showWarning("Поле \"Количество\" принимает только целое число.");
            return null;
        }));

        sizesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.getQuantity() > 0) {
                sizeCombo.setValue(newVal);
            }
        });

        fillProductData();
        loadSizes();
        updateActionButtons();
    }

    private void setupTable() {
        colSize.setCellValueFactory(data ->
                new SimpleStringProperty(SizeOption.formatSize(data.getValue().getSizeValue())));
        colAvailable.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getQuantity())));
    }

    private void fillProductData() {
        lblName.setText(product.getProductName());
        lblManufacturer.setText("Производитель: " + product.getManufacturerName());
        lblCategory.setText("Категория: " + product.getCategoryName() + " / " + product.getSubcategoryName());
        lblPrice.setText(String.format("Цена со скидкой: %.2f руб.", product.getFinalPrice()));

        String composition = product.getComposition();
        lblComposition.setText("Состав: " + (composition == null || composition.isBlank() ? "не указан" : composition));

        String description = product.getDescription();
        lblDescription.setText("Описание: " + (description == null || description.isBlank() ? "нет" : description));

        Image image = Service.loadProductImage(product.getImageName());
        imgProduct.setImage(image);
    }

    private void loadSizes() {
        try {
            allSizes = dbHandler.getSizes(product.getProductId());
            sizesTable.setItems(FXCollections.observableArrayList(allSizes));

            availableSizes = new ArrayList<>();
            for (SizeOption size : allSizes) {
                if (size.getQuantity() > 0) {
                    availableSizes.add(size);
                }
            }
            sizeCombo.setItems(FXCollections.observableArrayList(availableSizes));

            if (allSizes.isEmpty()) {
                lblSizeRange.setText("Размерный ряд: не указан");
                lblStockHint.setText("Для этого товара отсутствуют записи о наличии.");
                btnAddToOrder.setDisable(true);
                return;
            }

            StringBuilder range = new StringBuilder();
            for (int i = 0; i < allSizes.size(); i++) {
                if (i > 0) {
                    range.append(", ");
                }
                range.append(SizeOption.formatSize(allSizes.get(i).getSizeValue()));
            }
            lblSizeRange.setText("Размерный ряд: " + range);

            if (availableSizes.isEmpty()) {
                lblStockHint.setText("Доступных размеров для заказа нет.");
                btnAddToOrder.setDisable(true);
            } else {
                sizeCombo.getSelectionModel().selectFirst();
                sizesTable.getSelectionModel().select(availableSizes.get(0));
                lblStockHint.setText("");
            }
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить размеры товара.\n" + e.getMessage());
        }
    }

    private void updateActionButtons() {
        boolean editingExistingOrder = Service.returnToOrdersList && Service.editingOrder != null;
        btnGoToOrder.setText(editingExistingOrder ? "К списку заказов" : "Перейти к заказу");
        btnCancel.setText(editingExistingOrder ? "Отмена" : "Отказаться от заказа");
    }

    @FXML
    private void onAddToOrder() {
        SizeOption size = sizeCombo.getValue();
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

        int available = getAvailableQuantity(size.getStockItemId());
        if (quantity > available) {
            Service.showWarning("Недостаточно товара на складе.\nДля размера "
                    + SizeOption.formatSize(size.getSizeValue()) + " доступно " + available + " шт.");
            quantityField.requestFocus();
            return;
        }

        // Добавление позиции в существующий заказ (режим администратора из списка заказов).
        if (Service.returnToOrdersList && Service.editingOrder != null) {
            if (!Service.user.isAdmin()) {
                Service.showWarning("Добавлять позиции в заказ может только администратор.");
                return;
            }
            try {
                int orderId = Service.editingOrder.getOrderId();
                dbHandler.addOrderItem(orderId,
                        new com.example.shoesapp.Model.OrderItem(
                                size.getStockItemId(),
                                product.getProductName(),
                                product.getManufacturerName(),
                                size.getSizeValue(),
                                quantity,
                                product.getFinalPrice()));
                Service.showInfo("Позиция добавлена в заказ №" + orderId + ".");
                Service.selectedProduct = null;
                Service.returnToOrdersList = false;
                Service.editingOrder = new com.example.shoesapp.Model.Order(orderId, 0, "", java.time.LocalDate.now(), 0, 0);
                Service.navigate("OrdersList.fxml", "Список заказов");
            } catch (SQLException e) {
                Service.showError("Не удалось добавить позицию в заказ.\n" + e.getMessage());
            }
            return;
        }

        if (!mergeOrAdd(size, quantity, available)) {
            return;
        }

        quantityField.clear();
        Service.showInfo("Товар добавлен в заказ.");
    }

    private int getAvailableQuantity(int stockItemId) {
        for (SizeOption size : availableSizes) {
            if (size.getStockItemId() == stockItemId) {
                return size.getQuantity();
            }
        }
        return 0;
    }

    private boolean mergeOrAdd(SizeOption size, int quantity, int available) {
        for (com.example.shoesapp.Model.OrderItem existing : Service.draftOrder) {
            if (existing.getStockItemId() == size.getStockItemId()) {
                int newQuantity = existing.getQuantity() + quantity;
                if (newQuantity > available) {
                    Service.showWarning("Суммарное количество не может превышать остаток на складе (" + available + " шт.).");
                    return false;
                }
                existing.setQuantity(newQuantity);
                return true;
            }
        }
        Service.draftOrder.add(new com.example.shoesapp.Model.OrderItem(
                size.getStockItemId(),
                product.getProductName(),
                product.getManufacturerName(),
                size.getSizeValue(),
                quantity,
                product.getFinalPrice()));
        return true;
    }

    @FXML
    private void onGoToOrder() {
        if (Service.returnToOrdersList && Service.editingOrder != null) {
            Service.selectedProduct = null;
            Service.navigate("OrdersList.fxml", "Список заказов");
            return;
        }
        if (Service.draftOrder.isEmpty()) {
            Service.showWarning("Заказ пуст. Добавьте хотя бы один товар.");
            return;
        }
        Service.navigate("AddEditOrder.fxml", "Оформление заказа");
    }

    @FXML
    private void onCancel() {
        if (Service.returnToOrdersList && Service.editingOrder != null) {
            Service.selectedProduct = null;
            Service.returnToOrdersList = false;
            Service.navigate("OrdersList.fxml", "Список заказов");
            return;
        }
        if (!Service.draftOrder.isEmpty()) {
            if (!Service.confirm("Отказ от заказа",
                    "Отменить оформление и очистить текущий заказ?\nЭто действие нельзя отменить.")) {
                return;
            }
            Service.draftOrder.clear();
        }
        Service.selectedProduct = null;
        Service.navigateRoot("ProductsList.fxml", "Каталог обуви");
    }

    @FXML
    private void onBack() {
        Service.goBack();
    }
}
