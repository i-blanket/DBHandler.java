package com.example.shoesapp.Controller;

import com.example.shoesapp.Model.Order;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class OrderCardController {
    @FXML
    private Label orderArticleLabel;

    @FXML
    private Label orderStatusLabel;

    @FXML
    private Label pickUpAddressLabel;

    @FXML
    private Label orderDateLabel;

    @FXML
    private Label deliveryDateLabel;

    public void setOrderCardData(Order order) {
        orderArticleLabel.setText("Артикул заказа: " + order.getOrderArticle());
        orderStatusLabel.setText("Статус заказа: " + order.getOrderStatus());
        pickUpAddressLabel.setText("Пункт выдачи: " + order.getPickUpAddress());
        orderDateLabel.setText("Дата заказа: " + order.getOrderDate());
        deliveryDateLabel.setText(order.getDeliveryDate());
    }
}
