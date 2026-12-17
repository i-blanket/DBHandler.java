package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.HelloApplication;
import com.example.shoesapp.Model.Category;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Service;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProductsListController {

    private static final String SORT_NONE = "Без сортировки";
    private static final String SORT_ASC = "Цена: по возрастанию";
    private static final String SORT_DESC = "Цена: по убыванию";

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<Category> categoryCombo;

    @FXML
    private ComboBox<String> sortCombo;

    @FXML
    private ListView<Node> productsListView;

    @FXML
    private Text txtFIO;

    @FXML
    private Text txtRole;

    @FXML
    private Button btnCreateOrder;

    @FXML
    private Button btnOrders;

    private final DBHandler dbHandler = new DBHandler();
    private List<Product> allProducts = new ArrayList<>();

    @FXML
    public void initialize() {
        setupUserInfo();
        setupFilters();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        categoryCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        sortCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        loadData();
    }

    private void setupUserInfo() {
        if (Service.user == null) {
            txtFIO.setText("Гость");
            txtRole.setText("");
            searchField.setDisable(true);
            categoryCombo.setDisable(true);
            sortCombo.setDisable(true);
            btnCreateOrder.setVisible(false);
            btnCreateOrder.setManaged(false);
            btnOrders.setVisible(false);
            btnOrders.setManaged(false);
        } else {
            txtFIO.setText(Service.user.getFullName());
            txtRole.setText(Service.user.getRoleName());
            boolean isManagerOrAdmin = Service.user.isManagerOrAdmin();
            btnOrders.setVisible(isManagerOrAdmin);
            btnOrders.setManaged(isManagerOrAdmin);
            btnCreateOrder.setVisible(true);
            btnCreateOrder.setManaged(true);
        }
    }

    private void setupFilters() {
        categoryCombo.getItems().add(new Category(0, "Все категории"));
        categoryCombo.getSelectionModel().selectFirst();
        sortCombo.getItems().setAll(SORT_NONE, SORT_ASC, SORT_DESC);
        sortCombo.getSelectionModel().select(SORT_NONE);
    }

    private void loadData() {
        try {
            List<Category> categories = dbHandler.getCategories();
            Category selected = categoryCombo.getValue();
            categoryCombo.getItems().setAll(new Category(0, "Все категории"));
            categoryCombo.getItems().addAll(categories);
            if (selected != null && selected.getCategoryId() != 0) {
                selectCategoryById(selected.getCategoryId());
            } else {
                categoryCombo.getSelectionModel().selectFirst();
            }

            allProducts = dbHandler.getProducts();
            applyFilters();
        } catch (SQLException e) {
            Service.showError("Не удалось загрузить данные.\n" + e.getMessage());
        }
    }

    private void selectCategoryById(int categoryId) {
        for (Category c : categoryCombo.getItems()) {
            if (c.getCategoryId() == categoryId) {
                categoryCombo.getSelectionModel().select(c);
                return;
            }
        }
        categoryCombo.getSelectionModel().selectFirst();
    }

    private void applyFilters() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        Category selectedCategory = categoryCombo.getValue();
        String sortMode = sortCombo.getValue();

        List<Product> filtered = new ArrayList<>();
        for (Product product : allProducts) {
            // поиск
            boolean matchesQuery = query.isEmpty()
                    || (product.getProductName() != null && product.getProductName().toLowerCase().contains(query))
                    || (product.getDescription() != null && product.getDescription().toLowerCase().contains(query));

            // фильтрация
            boolean matchesCategory = selectedCategory == null
                    || selectedCategory.getCategoryId() == 0
                    || product.getCategoryId() == selectedCategory.getCategoryId();

            if (matchesQuery && matchesCategory) {
                filtered.add(product);
            }
        }

        // сортировка
        if (SORT_ASC.equals(sortMode)) {
            filtered.sort(Comparator.comparingDouble(Product::getFinalPrice));
        } else if (SORT_DESC.equals(sortMode)) {
            filtered.sort(Comparator.comparingDouble(Product::getFinalPrice).reversed());
        }

        renderProducts(filtered);
    }

    private void renderProducts(List<Product> products) {
        productsListView.getItems().clear();
        for (Product product : products) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        HelloApplication.class.getResource("/fxml/ProductCard.fxml"));
                Node card = loader.load();
                ProductCardController controller = loader.getController();
                controller.setProductCardData(product);
                card.setOnMouseClicked((MouseEvent event) -> openProduct(product));
                productsListView.getItems().add(card);
            } catch (IOException e) {
                Service.showError("Не удалось отобразить карточку товара.\n" + e.getMessage());
                return;
            }
        }
    }

    private void openProduct(Product product) {
        if (product == null) {
            return;
        }
        if (Service.user == null) {
            Service.showWarning("Для просмотра товара необходимо авторизоваться.");
            return;
        }
        Service.selectedProduct = product;
        Service.navigate("ProductView.fxml", "Просмотр товара");
    }

    @FXML
    private void onCreateOrder() {
        if (Service.user == null) {
            Service.showWarning("Для оформления заказа необходимо авторизоваться.");
            return;
        }
        if (Service.user.isManagerOrAdmin()) {
            Service.editingOrder = null;
            Service.selectedProduct = null;
            Service.navigate("AddEditOrder.fxml", "Оформление заказа");
            return;
        }
        if (Service.draftOrder.isEmpty()) {
            Service.showWarning("Сначала добавьте товар в заказ.");
            return;
        }
        Service.navigate("AddEditOrder.fxml", "Оформление заказа");
    }

    @FXML
    private void onOrders() {
        if (Service.user == null) {
            Service.showWarning("Для просмотра заказов необходимо авторизоваться.");
            return;
        }
        if (Service.user.isManagerOrAdmin()) {
            Service.returnToOrdersList = false;
            Service.editingOrder = null;
            Service.navigate("OrdersList.fxml", "Список заказов");
            return;
        }
        if (Service.draftOrder.isEmpty()) {
            Service.showInfo("Текущий заказ пуст.");
            return;
        }
        Service.navigate("AddEditOrder.fxml", "Оформление заказа");
    }

    @FXML
    private void onLogout() {
        if (!Service.confirm("Выход", "Вы уверены, что хотите выйти из аккаунта?")) {
            return;
        }
        Service.logoutToSignIn();
    }
}
