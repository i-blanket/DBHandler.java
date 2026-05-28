package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.HelloApplication;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;

public class ProductsListController {

    @FXML
    private Button btnBackSignIn;

    @FXML
    private Button btnAddProduct; //

    @FXML
    private Button btnOrders;

    @FXML
    private Button btnDeleteProduct; //

    @FXML
    private ListView<Node> productsListView;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> quantitySortCombo;

    @FXML
    private ComboBox<String> providersCombo;

    @FXML
    private GridPane gridFooter;

    @FXML
    private GridPane gridSort;

    @FXML
    private Text txtFIO;

    @FXML
    private Text txtRole;

    Service service = new Service();
    DBHandler dbHandler = new DBHandler();

    ArrayList<Product> allProducts = new ArrayList<>();
    ArrayList<Product> productsList = new ArrayList<>();

    public void initialize() throws SQLException, ClassNotFoundException, IOException {
        quantitySortCombo.getItems().addAll(
                "Без сортировки",
                "По возрастанию количества товара",
                "По убыванию количества товара"
        );
        quantitySortCombo.getSelectionModel().selectFirst();

        loadProviders();
        loadProducts();
        loadProductsInLV();
        loadFilteredProducts();

        if (Service.user == null) {
            btnOrders.setVisible(false);
            btnOrders.setManaged(false);
        } else {
            String role = Service.user.getRole();

            if (role.equals("Менеджер") || role.equals("Администратор")) {
                btnOrders.setVisible(true);
                btnOrders.setManaged(true);
            } else {
                btnOrders.setVisible(false);
                btnOrders.setManaged(false);
            }
        }

        //providersCombo.getItems().addAll("Все поставщики");
        //providersCombo.getSelectionModel().selectFirst();
        // Загрузка данных при старте формы
        /*try {
            loadProviders();
            loadFilteredProducts();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            service.showAlert("Ошибка", "Не удалось загрузить данные: " + e.getMessage(), 3);
        }*/

        configureInterfaceByRole();
    }

    private void configureInterfaceByRole() {
        if (Service.user == null) {
            txtRole.setText("Гость");
            txtFIO.setVisible(false);
            //gridSort.setVisible(false);
            //gridFooter.setVisible(false);
            return;
        }

        txtFIO.setText(Service.user.getFullName());
        txtRole.setText(Service.user.getRole());

        String role = Service.user.getRole();

        if (role.equals("Авторизованный клиент")) {
            gridSort.setVisible(false);
            gridFooter.setVisible(false);
        } else if (role.equals("Менеджер")) {
            gridSort.setVisible(true);
            gridFooter.setVisible(false);
        } else if (role.equals("Администратор")) {
            gridSort.setVisible(true);
            gridFooter.setVisible(true);
        }
    }

    public void btnBackSignInClick(ActionEvent actionEvent) throws IOException {
        Service.user = null;
        service.loadScene("SignIn.fxml", "Авторизация");
        btnBackSignIn.getScene().getWindow().hide();
    }

    public void clicBtnAddProduct(ActionEvent actionEvent) throws IOException {
        service.loadScene("AddEdit.fxml", "Добавить");
        btnBackSignIn.getScene().getWindow().hide();
    }

    private void loadProviders() throws SQLException, ClassNotFoundException {
        //providersCombo.getItems().add("Все поставщики");
        //dbHandler.DBConnection();
        //String query = "SELECT * FROM providers";
        //ResultSet rs = dbHandler.executeQuery(query);
        providersCombo.getItems().clear();
        providersCombo.getItems().add("Все поставщики");

        dbHandler.DBConnection();
        String query = "SELECT provider_name FROM providers ORDER BY provider_name";
        ResultSet rs = dbHandler.executeQuery(query);

        while (rs.next()) {
            String provider = rs.getString("provider_name");
            providersCombo.getItems().add(provider);
        }

        providersCombo.getSelectionModel().selectFirst();
        rs.close();
    }

    private void createProductCard(ResultSet rs) throws SQLException {
        allProducts.clear();

        while (rs.next()) {
            String article = rs.getString("article");
            String name = rs.getString("product_name");
            String description = rs.getString("product_description");
            String img = rs.getString("image");
            int discount = rs.getInt("current_discount");
            int quantity = rs.getInt("quantity");
            double price = rs.getDouble("price");
            String provider = rs.getString("provider_name");
            int categoryProduct = rs.getInt("product_category");
            int manufacturer = rs.getInt("manufacturer");
            String unitProduct = rs.getString("unit");

            Product product = new Product(article, name, description, img,
                    discount, price, quantity, provider,
                    categoryProduct, unitProduct, manufacturer);

            allProducts.add(product);
        }

        rs.close();
        productsList = new ArrayList<>(allProducts);
    }

    private void loadProducts() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();
        String query = "select * " +
        "from products as p " +
        "inner join product_names as pn on p.product_name = pn.id " +
        "inner join providers pr on p.provider = pr.id;";

        ResultSet rs = dbHandler.executeQuery(query);
        createProductCard(rs);
    }

    /*private void loadFilteredProducts() throws SQLException, ClassNotFoundException {
        String q = searchField.getText().trim();

        String query = String.format(
                "SELECT * " +
                        "FROM products AS p " +
                        "JOIN product_names pn ON p.product_name = pn.id " +
                        "JOIN manufacturers m ON p.manufacturer = m.id " +
                        "JOIN product_categories pc ON p.product_category = pc.id " +
                        "JOIN providers pr ON p.provider = pr.id " +
                        "WHERE pn.name ILIKE '%%%s%%' " +
                        "OR pc.category ILIKE '%%%s%%' " +
                        "OR p.article ILIKE '%%%s%%' " +
                        "OR p.unit ILIKE '%%%s%%' " +
                        "OR p.product_description ILIKE '%%%s%%' " +
                        "OR pr.provider_name ILIKE '%%%s%%' " +
                        "OR m.manufacturer ILIKE '%%%s%%'",
                q, q, q, q, q, q, q
        );

        ResultSet rs = dbHandler.executeQuery(query);
        createProductCard(rs);

        String selectedProvider = providersCombo.getValue();

        if (selectedProvider != null && !selectedProvider.equals("Все поставщики")) {
            productsList.clear();
            for (Product p : allProducts) {
                if (p.getProvider().equals(selectedProvider)) {
                    productsList.add(p);
                }
            }
        }

        String sortValue = quantitySortCombo.getValue();

        if (sortValue.equals("По возрастанию количества товара")) {
            productsList.sort(Comparator.comparingInt(Product::getQuantity));
        } else if (sortValue.equals("По убыванию количества товара")) {
            productsList.sort(Comparator.comparingInt(Product::getQuantity).reversed());
        }

        loadProductsInLV();

    }*/

    private void loadFilteredProducts() {
        try {
            String q = searchField.getText().trim();

            String query = String.format(
                    "SELECT * " +
                            "FROM products AS p " +
                            "JOIN product_names pn ON p.product_name = pn.id " +
                            "JOIN manufacturers m ON p.manufacturer = m.id " +
                            "JOIN product_categories pc ON p.product_category = pc.id " +
                            "JOIN providers pr ON p.provider = pr.id " +
                            "WHERE pn.name ILIKE '%%%s%%' " +
                            "OR pc.category ILIKE '%%%s%%' " +
                            "OR p.article ILIKE '%%%s%%' " +
                            "OR p.unit ILIKE '%%%s%%' " +
                            "OR p.product_description ILIKE '%%%s%%' " +
                            "OR pr.provider_name ILIKE '%%%s%%' " +
                            "OR m.manufacturer ILIKE '%%%s%%'",
                    q, q, q, q, q, q, q
            );

            ResultSet rs = dbHandler.executeQuery(query);
            createProductCard(rs);

            String selectedProvider = providersCombo.getValue();
            productsList.clear();

            if (selectedProvider == null || selectedProvider.equals("Все поставщики")) {
                productsList.addAll(allProducts);
            } else {
                for (Product p : allProducts) {
                    if (p.getProvider().equals(selectedProvider)) {
                        productsList.add(p);
                    }
                }
            }

            String sortValue = quantitySortCombo.getValue();
            if (sortValue != null) {
                if (sortValue.equals("По возрастанию количества товара")) {
                    productsList.sort(Comparator.comparingInt(Product::getQuantity));
                } else if (sortValue.equals("По убыванию количества товара")) {
                    productsList.sort(Comparator.comparingInt(Product::getQuantity).reversed());
                }
            }

            loadProductsInLV();

        } catch (SQLException e) {
            e.printStackTrace();
            service.showAlert("Ошибка БД", "Ошибка при выполнении запроса: " + e.getMessage(), 3);
        } catch (IOException e) {
            e.printStackTrace();
            service.showAlert("Ошибка интерфейса", "Ошибка при загрузке карточек: " + e.getMessage(), 3);
        }
    }

    private void loadProductsInLV() throws IOException {
        productsListView.getItems().clear();

        for (Product p : productsList) {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    HelloApplication.class.getResource("fxml/ProductCard.fxml")
            );

            Node root = fxmlLoader.load();
            ProductCardController controller = fxmlLoader.getController();

            if (p.getQuantity() == 0) {
                root.setStyle("-fx-background-color: #87cefa;");
            } else {
                int discount = p.getDiscount();
                if (discount > 0) {
                    double totalPrice = p.getPrice() - (p.getPrice() / 100.0 * discount);
                    p.setTotalPrice(totalPrice);

                    if (discount > 15) {
                        root.setStyle("-fx-background-color: #7FFF00;");
                    } else {
                        root.setStyle("");
                    }
                }
            }

            controller.setProductCardData(p);
            productsListView.getItems().add(root);
        }
    }

    public void onSearchKeyReleased(KeyEvent keyEvent) throws SQLException, IOException {
        loadFilteredProducts();
    }

    public void onProviderChanged(ActionEvent actionEvent) throws SQLException, IOException {
        loadFilteredProducts();
    }

    public void onQuantitySortChanged(ActionEvent actionEvent)
            throws SQLException, IOException {
        loadFilteredProducts();
    }

    public void deleteProductLV(ActionEvent actionEvent) throws SQLException, ClassNotFoundException, IOException {
        int selectedIndex = productsListView.getSelectionModel().getSelectedIndex();

        if (selectedIndex < 0) {
            service.showAlert("Предупреждение", "Товар не выбран", 0);
            return;
        }

        Product selectedProduct = productsList.get(selectedIndex);
        String article = selectedProduct.getArticle();

        dbHandler.DBConnection();

        String deleteFromOrders = String.format(
                "DELETE FROM products_orders WHERE product='%s';",
                article
        );
        dbHandler.executeUpdate(deleteFromOrders);

        String deleteFromProducts = String.format(
                "DELETE FROM products WHERE article='%s';",
                article
        );
        int count = dbHandler.executeUpdate(deleteFromProducts);

        if (count > 0) {
            service.showAlert("Информация", "Товар удален", 2);
        } else {
            service.showAlert("Информация", "Товар не удален", 2);
        }

        loadProducts();
        loadProductsInLV();
    }

    public void handleListViewClick(MouseEvent mouseEvent) throws IOException {
        if (mouseEvent.getClickCount() > 1) {
            int index = productsListView.getSelectionModel().getSelectedIndex();

            if (index >= 0) {
                Product product = productsList.get(index);
                Service.product = product;
                productsListView.getScene().getWindow().hide();
                service.loadScene("AddEdit.fxml", "Редактирование");
            }
        }
    }

    // добавлено не из практики
    public void btnOrdersClick(ActionEvent actionEvent) throws IOException {
        service.loadScene("OrdersList.fxml", "Список заказов");
        btnBackSignIn.getScene().getWindow().hide(); // или используйте любой другой элемент формы, например, btnAddProduct
    }
}
