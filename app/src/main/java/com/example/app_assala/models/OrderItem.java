package com.example.app_assala.models;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private double price;
    private int quantity;
    private String imageUrl;
    private int imageResId;
    private String artisanId;

    public OrderItem() {
        // Required for Firestore
    }

    public OrderItem(String productId, String productName, double price, int quantity, String imageUrl, int imageResId) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.imageResId = imageResId;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getArtisanId() { return artisanId; }
    public void setArtisanId(String artisanId) { this.artisanId = artisanId; }
}
