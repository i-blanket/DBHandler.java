package com.example.shoesapp.Model;

public class SizeOption {

    private final int stockItemId;
    private final double sizeValue;
    private final int quantity;

    public SizeOption(int stockItemId, double sizeValue, int quantity) {
        this.stockItemId = stockItemId;
        this.sizeValue = sizeValue;
        this.quantity = quantity;
    }

    public int getStockItemId() {
        return stockItemId;
    }

    public double getSizeValue() {
        return sizeValue;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return "Размер " + formatSize(sizeValue) + " (доступно: " + quantity + ")";
    }

    public static String formatSize(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((int) value);
        }
        return String.valueOf(value);
    }
}
