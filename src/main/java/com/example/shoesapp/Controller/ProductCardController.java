package com.example.shoesapp.Controller;

import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

public class ProductCardController {

    private static final String LIGHT_RED_BACKGROUND = "-fx-background-color: #FFB6B6;";
    private static final String DEFAULT_BACKGROUND = "";

    @FXML
    private AnchorPane cardRoot;

    @FXML
    private ImageView imgCard;

    @FXML
    private Label aboutProduct;

    @FXML
    private Label categoryProduct;

    @FXML
    private Label quantityProduct;

    @FXML
    private Label compound;

    @FXML
    private Label priceProduct;

    public void setProductCardData(Product product) {
        aboutProduct.setText(product.getManufacturerName() + " | " + product.getProductName());
        categoryProduct.setText("Категория: " + product.getCategoryName() + " / " + product.getSubcategoryName());

        String composition = product.getComposition();
        compound.setText("Состав: " + (composition == null || composition.isBlank() ? "не указан" : composition));

        int totalQuantity = product.getQuantity();
        quantityProduct.setText("Количество: " + (totalQuantity > 5 ? "много" : "мало"));

        priceProduct.setText(String.format("Цена:%n%.2f руб.", product.getFinalPrice()));

        cardRoot.setStyle(totalQuantity <= 3 ? LIGHT_RED_BACKGROUND : DEFAULT_BACKGROUND);

        Image image = Service.loadProductImage(product.getImageName());
        imgCard.setImage(image);

        StringBuilder tooltip = new StringBuilder(product.getProductName());
        if (product.getDescription() != null && !product.getDescription().isBlank()) {
            tooltip.append("\n").append(product.getDescription());
        }
        if (product.isDiscounted()) {
            tooltip.append("\nСкидка 25%: товар не продавался в прошлом календарном месяце.");
        }
        aboutProduct.setTooltip(new Tooltip(tooltip.toString()));
    }
}
