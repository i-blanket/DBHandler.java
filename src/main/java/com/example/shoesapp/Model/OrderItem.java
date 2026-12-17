package com.example.shoesapp.Model;

public class OrderItem {

    private final int orderItemId;
    private final int stockItemId;
    private final String productName;
    private final String manufacturerName;
    private final double sizeValue;
    private int quantity;
    private final double unitPrice;

    public OrderItem(int orderItemId, int stockItemId, String productName, String manufacturerName,
                     double sizeValue, int quantity, double unitPrice) {
        this.orderItemId = orderItemId;
        this.stockItemId = stockItemId;
        this.productName = productName;
        this.manufacturerName = manufacturerName;
        this.sizeValue = sizeValue;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public OrderItem(int stockItemId, String productName, String manufacturerName,
                     double sizeValue, int quantity, double unitPrice) {
        this(0, stockItemId, productName, manufacturerName, sizeValue, quantity, unitPrice);
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public int getStockItemId() {
        return stockItemId;
    }

    public String getProductName() {
        return productName;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public double getSizeValue() {
        return sizeValue;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    public String getPositionLabel() {
        return productName + " - " + manufacturerName;
    }
}
