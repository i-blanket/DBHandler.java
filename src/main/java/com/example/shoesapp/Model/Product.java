package com.example.shoesapp.Model;

public class Product {
    private String article;
    private String name;
    private String description;
    private String imageName;
    private int discount;
    private double price;
    private int quantity;
    private String provider;
    private int category;
    private double totalPrice;
    private int manufacturer;
    private String unitProduct;

    public Product(String article, String name, String description,
                   String imageName, int discount, double price,
                   int quantity, String provider, int category,
                   String unit, int manufacturer) {
        this.article = article;
        this.name = name;
        this.description = description;
        this.imageName = imageName;
        this.discount = discount;
        this.price = price;
        this.quantity = quantity;
        this.provider = provider;
        this.category = category;
        this.unitProduct = unit;
        this.manufacturer = manufacturer;
        // Изначально итоговая цена равна обычной, пересчитаем позже если есть скидка
        this.totalPrice = price;
    }

    public String getArticle() { return article; }
    public void setArticle(String article) { this.article = article; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public int getCategory() { return category; }
    public void setCategory(int category) { this.category = category; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public int getManufacturer() { return manufacturer; }
    public void setManufacturer(int manufacturer) { this.manufacturer = manufacturer; }

    public String getUnitProduct() { return unitProduct; }
    public void setUnitProduct(String unitProduct) { this.unitProduct = unitProduct; }

}