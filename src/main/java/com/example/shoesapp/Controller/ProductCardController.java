package com.example.shoesapp.Controller;

import com.example.shoesapp.Model.Product;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.File;

public class ProductCardController {

    @FXML
    private ImageView imgCard;

    @FXML
    private Label nameProduct;

    @FXML
    private Label descriptionProduct;

    @FXML
    private Label provider;

    @FXML
    private Text txtPrice;

    @FXML
    private Label txtTotalPrice;

    @FXML
    private Label txtQuantity;

    @FXML
    private Label txtDiscount;

    @FXML
    private AnchorPane cardRoot; // Для изменения цвета фона

    public void setProductCardData(Product product) {
        nameProduct.setText("Категория товара | " + product.getName());
        descriptionProduct.setText("Описание товара: " + product.getDescription());
        txtDiscount.setText("Действующая скидка " + product.getDiscount());
        txtPrice.setText("Цена: " + product.getPrice());
        txtQuantity.setText("Количество: " + product.getQuantity());
        provider.setText("Поставщик: " + product.getProvider());

        txtPrice.setFill(Color.BLACK);

        if (product.getTotalPrice() != 0.0) {
            txtTotalPrice.setVisible(true);
            txtTotalPrice.setText("Итоговая цена с учетом скидки "
                    + product.getTotalPrice());
            txtPrice.setFill(Color.RED);
            txtPrice.setStyle("-fx-strikethrough: true;");
        } else {
            txtTotalPrice.setVisible(false);
        }

        String path = product.getImageName();

        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            String imagePath = file.getAbsolutePath();
            Image image = new Image(file.toURI().toString());
            imgCard.setImage(image);
        } else {
            imgCard.setImage(null);
        }
    }
}