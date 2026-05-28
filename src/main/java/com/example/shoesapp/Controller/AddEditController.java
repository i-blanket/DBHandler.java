package com.example.shoesapp.Controller;

import com.example.shoesapp.DBHandler;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AddEditController {

    @FXML
    private TextField articulValue;

    @FXML
    private Button btnBackProductForm;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private ComboBox<String> nameComboBox;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField discountField;

    @FXML
    private ComboBox<String> manufacturerComboBox;

    @FXML
    private ComboBox<String> providersComboBox;

    @FXML
    private TextField priceField;

    @FXML
    private ImageView productImageView;

    @FXML
    private TextField stockField;

    @FXML
    private TextField unitField;


    String imagePath;

    DBHandler dbHandler = new DBHandler();
    Service service = new Service();
    Product product = Service.product;

    public void initialize() throws SQLException, ClassNotFoundException {
        loadNameProduct();
        loadCategoryProduct();
        loadManufactures();
        loadProviders();

        if (product != null) {
            editProvider();
        } else {
            setPlaceholderImage();
        }
    }

    private void loadNameProduct() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();
        String query = "SELECT * FROM \"product_names\"";
        ResultSet rs = dbHandler.executeQuery(query);

        while (rs.next()) {
            String nameProduct = rs.getString("name");
            nameComboBox.getItems().add(nameProduct);
        }

        nameComboBox.getSelectionModel().selectFirst();
    }

    private void loadCategoryProduct() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();
        String query = "SELECT * FROM \"product_categories\"";
        ResultSet rs = dbHandler.executeQuery(query);
        while (rs.next()) {
            String categoryProduct = rs.getString("category");
            categoryComboBox.getItems().add(categoryProduct);
        }
        categoryComboBox.getSelectionModel().selectFirst();
    }

    private void loadManufactures() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();
        String query = "SELECT * FROM \"manufacturers\"";
        ResultSet rs = dbHandler.executeQuery(query);
        while (rs.next()) {
            String manufacturer = rs.getString("manufacturer");
            manufacturerComboBox.getItems().add(manufacturer);
        }
        manufacturerComboBox.getSelectionModel().selectFirst();
    }

    private void loadProviders() throws SQLException, ClassNotFoundException {
        dbHandler.DBConnection();
        String query = "SELECT * FROM \"providers\"";
        ResultSet rs = dbHandler.executeQuery(query);
        while (rs.next()) {
            String providers = rs.getString("provider_name");
            providersComboBox.getItems().add(providers);
        }
        providersComboBox.getSelectionModel().selectFirst();
    }

    public void onChooseImage(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите изображение товара");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(btnBackProductForm.getScene().getWindow());

        if (file != null) {
            imagePath = file.getAbsolutePath();
            Image image = new Image(file.toURI().toString());
            productImageView.setImage(image);
        }
    }

    public void onResetImage(ActionEvent actionEvent) {
        imagePath = null;
        setPlaceholderImage();
    }

    private void setPlaceholderImage() {
        String path = "/Users/nikitamaslov/IdeaProjects/Shoes/src/main/resources/com/example/obuv/image/picture.png";
        File file = new File(path);

        if (file != null) {
            imagePath = file.getAbsolutePath();
            Image image = new Image(file.toURI().toString());
            productImageView.setImage(image);
        } else {
            productImageView.setImage(null);
        }
    }

    public void onSave(ActionEvent actionEvent)
            throws SQLException, ClassNotFoundException, IOException, InterruptedException {

        System.out.println("Кнопка 'Сохранить' нажата!");

        String articul = articulValue.getText().trim();
        int idNameProduct = nameComboBox.getSelectionModel().getSelectedIndex() + 1;
        int idCategoryProduct = categoryComboBox.getSelectionModel().getSelectedIndex() + 1;
        String description = descriptionArea.getText().trim();
        int idManufacturer = manufacturerComboBox.getSelectionModel().getSelectedIndex() + 1;
        int idProvider = providersComboBox.getSelectionModel().getSelectedIndex() + 1;
        String priceProduct = priceField.getText().trim();
        String unitProduct = unitField.getText().trim();
        String quantityProduct = stockField.getText().trim();
        String discountProduct = discountField.getText().trim();

        dbHandler.DBConnection();

        if (product == null) {
            String query = String.format("INSERT INTO \"products\" " +
                            "(article, product_name, unit, price, provider, manufacturer, product_category, current_discount, quantity, product_description, image) " +
                            "VALUES('%s', %s, '%s', %s, %s, %s, %s, %s, %s, '%s', '%s');",
                    articul, idNameProduct, unitProduct, priceProduct, idProvider, idManufacturer,
                    idCategoryProduct, discountProduct, quantityProduct, description, imagePath);
            dbHandler.executeUpdate(query);
        } else {
            String query = String.format("UPDATE \"products\" " +
                            "SET product_name=%s, unit='%s', price=%s, provider=%s, manufacturer=%s, " +
                            "product_category=%s, current_discount=%s, quantity=%s, product_description='%s', image='%s' " +
                            "WHERE article='%s';",
                    idNameProduct, unitProduct, priceProduct, idProvider, idManufacturer,
                    idCategoryProduct, discountProduct, quantityProduct, description, imagePath, articul);
            dbHandler.executeUpdate(query);
        }

        Service.product = null;
        service.loadScene("ProductsList.fxml", "Список продуктов");
        btnBackProductForm.getScene().getWindow().hide();

        /*String query = String.format("INSERT INTO \"products\" " +
                        "(article, product_name, unit, price, provider, manufacturer, product_category, " +
                        "current_discount, quantity, product_description, image) " +
                        "VALUES('%s', %s, '%s', %s, %s, %s, %s, %s, %s, '%s', '%s');",
                articul,
                idNameProduct,
                unitProduct,
                priceProduct,
                idProvider,
                idManufacturer,
                idCategoryProduct,
                discountProduct,
                quantityProduct,
                description,
                imagePath);

        int count = dbHandler.executeUpdate(query);

        if (count > 0) {
            service.showAlert("Информация", "Товар добавлен", 2);
        } else {
            service.showAlert("Информация", "Товар не добавлен", 2);
        }

        service.loadScene("ProductsList.fxml", "Список продуктов");
        btnBackProductForm.getScene().getWindow().hide();*/
    }

    public void clickBtnBackProductForm(ActionEvent actionEvent) throws IOException {
        Service service = new Service();
        service.loadScene("ProductsList.fxml", "Список Продуктов");
        btnBackProductForm.getScene().getWindow().hide();
    }

    private void editProvider() {
        articulValue.setText(product.getArticle());
        articulValue.setDisable(true);

        nameComboBox.setValue(product.getName());
        categoryComboBox.getSelectionModel().select(product.getCategory() - 1);
        descriptionArea.setText(product.getDescription());
        providersComboBox.setValue(product.getProvider());
        priceField.setText(String.valueOf(product.getPrice()));
        unitField.setText(product.getUnitProduct());
        stockField.setText(String.valueOf(product.getQuantity()));
        discountField.setText(String.valueOf(product.getDiscount()));
        manufacturerComboBox.getSelectionModel().select(product.getManufacturer() - 1);

        imagePath = product.getImageName();

        if (imagePath != null && !imagePath.isEmpty()) {
            File file = new File(imagePath);
            Image image = new Image(file.toURI().toString());
            productImageView.setImage(image);
        } else {
            setPlaceholderImage();
        }
    }
}
