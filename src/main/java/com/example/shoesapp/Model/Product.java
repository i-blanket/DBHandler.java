package com.example.shoesapp.Model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {

    private static final BigDecimal DISCOUNT_MULTIPLIER = BigDecimal.valueOf(0.75);

    private final int productId;
    private final String productName;
    private final String description;
    private final String composition;
    private final String imageName;
    private final double price;
    private final int categoryId;
    private final String categoryName;
    private final String subcategoryName;
    private final String manufacturerName;
    private final int quantity;
    private final boolean discounted;

    public Product(int productId, String productName, String description, String composition,
                   String imageName, double price, int categoryId, String categoryName,
                   String subcategoryName, String manufacturerName, int quantity,
                   boolean discounted) {
        this.productId = productId;
        this.productName = productName;
        this.description = description;
        this.composition = composition;
        this.imageName = imageName;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.subcategoryName = subcategoryName;
        this.manufacturerName = manufacturerName;
        this.quantity = quantity;
        this.discounted = discounted;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getDescription() {
        return description;
    }

    public String getComposition() {
        return composition;
    }

    public String getImageName() {
        return imageName;
    }

    public double getPrice() {
        return price;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getSubcategoryName() {
        return subcategoryName;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isDiscounted() {
        return discounted;
    }


     //скидка
    public double getFinalPrice() {
        if (!discounted) {
            return price;
        }
        return BigDecimal.valueOf(price)
                .multiply(DISCOUNT_MULTIPLIER)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public String toString() {
        return productName + " (" + manufacturerName + ")";
    }
}
