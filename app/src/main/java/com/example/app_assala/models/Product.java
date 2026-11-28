package com.example.app_assala.models;

import java.io.Serializable;

public class Product implements Serializable {
    private String id;
    private String name;
    private String description;
    private double price;
    private int stock;
    private String imageUrl;
    private int imageResId;
    private String category; // "Tissage & Margoum", "Gastronomie & Dattes", "Poterie", "Vêtements", "Bijoux"
    private String region;   // "Tozeur", "Tataouine", "Gabès", "Douz"
    private String artisanId;
    private String artisanName;
    private String originStory;
    private double rating;
    private int reviewsCount;
    private boolean isAuthenticBadge;

    public Product() {
        // Required for Firestore
    }

    public Product(String id, String name, String description, double price, int stock,
                   String imageUrl, int imageResId, String category, String region, String artisanId,
                   String artisanName, String originStory, double rating, int reviewsCount,
                   boolean isAuthenticBadge) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.imageResId = imageResId;
        this.category = category;
        this.region = region;
        this.artisanId = artisanId;
        this.artisanName = artisanName;
        this.originStory = originStory;
        this.rating = rating;
        this.reviewsCount = reviewsCount;
        this.isAuthenticBadge = isAuthenticBadge;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getArtisanId() { return artisanId; }
    public void setArtisanId(String artisanId) { this.artisanId = artisanId; }

    public String getArtisanName() { return artisanName; }
    public void setArtisanName(String artisanName) { this.artisanName = artisanName; }

    public String getOriginStory() { return originStory; }
    public void setOriginStory(String originStory) { this.originStory = originStory; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewsCount() { return reviewsCount; }
    public void setReviewsCount(int reviewsCount) { this.reviewsCount = reviewsCount; }

    public boolean isAuthenticBadge() { return isAuthenticBadge; }
    public void setAuthenticBadge(boolean authenticBadge) { isAuthenticBadge = authenticBadge; }
}
