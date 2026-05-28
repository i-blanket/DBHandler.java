package com.example.shoesapp.Model;

public class Order {
    private int orderNumber;
    private String orderArticle;
    private String orderStatus;
    private String orderDate;
    private String deliveryDate;
    private String pickUpAddress;

    private int pickUpAddressId;
    private int clientId;
    private String clientName;
    private int codeToReceive;
    private String productArticle;
    private int productQuantity;

    public Order(int orderNumber, String orderArticle, String orderStatus,
                 String orderDate, String deliveryDate, String pickUpAddress,
                 int pickUpAddressId, int clientId, String clientName,
                 int codeToReceive, String productArticle, int productQuantity) {
        this.orderNumber = orderNumber;
        this.orderArticle = orderArticle;
        this.orderStatus = orderStatus;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.pickUpAddress = pickUpAddress;
        this.pickUpAddressId = pickUpAddressId;
        this.clientId = clientId;
        this.clientName = clientName;
        this.codeToReceive = codeToReceive;
        this.productArticle = productArticle;
        this.productQuantity = productQuantity;
    }

    public int getOrderNumber() { return orderNumber; }
    public String getOrderArticle() { return orderArticle; }
    public String getOrderStatus() { return orderStatus; }
    public String getOrderDate() { return orderDate; }
    public String getDeliveryDate() { return deliveryDate; }
    public String getPickUpAddress() { return pickUpAddress; }

    public void setOrderNumber(int orderNumber) { this.orderNumber = orderNumber; }
    public void setOrderArticle(String orderArticle) { this.orderArticle = orderArticle; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }
    public void setPickUpAddress(String pickUpAddress) { this.pickUpAddress = pickUpAddress; }
    public int getPickUpAddressId() { return pickUpAddressId; }
    public void setPickUpAddressId(int pickUpAddressId) { this.pickUpAddressId = pickUpAddressId; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public int getCodeToReceive() { return codeToReceive; }
    public void setCodeToReceive(int codeToReceive) { this.codeToReceive = codeToReceive; }
    public String getProductArticle() { return productArticle; }
    public void setProductArticle(String productArticle) { this.productArticle = productArticle; }
    public int getProductQuantity() { return productQuantity; }
    public void setProductQuantity(int productQuantity) { this.productQuantity = productQuantity; }
}
