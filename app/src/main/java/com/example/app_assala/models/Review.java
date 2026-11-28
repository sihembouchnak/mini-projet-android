package com.example.app_assala.models;

import java.io.Serializable;

public class Review implements Serializable {
    private String id;
    private String productId;
    private String clientId;
    private String clientName;
    private float rating;
    private String comment;
    private long createdAt;

    public Review() {
        // Required for Firestore
    }

    public Review(String id, String productId, String clientId, String clientName, float rating, String comment, long createdAt) {
        this.id = id;
        this.productId = productId;
        this.clientId = clientId;
        this.clientName = clientName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
