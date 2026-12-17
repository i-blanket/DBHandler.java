package com.example.shoesapp.Model;

import java.time.LocalDate;

public class Order {

    private final int orderId;
    private final int userId;
    private final String clientName;
    private final LocalDate orderDate;
    private final int itemsCount;
    private final double total;

    public Order(int orderId, int userId, String clientName, LocalDate orderDate,
                 int itemsCount, double total) {
        this.orderId = orderId;
        this.userId = userId;
        this.clientName = clientName;
        this.orderDate = orderDate;
        this.itemsCount = itemsCount;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getUserId() {
        return userId;
    }

    public String getClientName() {
        return clientName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public int getItemsCount() {
        return itemsCount;
    }

    public double getTotal() {
        return total;
    }
}
