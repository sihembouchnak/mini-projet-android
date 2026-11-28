package com.example.app_assala.models;

import java.io.Serializable;

public class User implements Serializable {
    private String uid;
    private String nom;
    private String email;
    private String role; // "client", "artisan", "admin"
    private String telephone;
    private String region; // "Tozeur", "Tataouine", "Gabès", "Douz"
    private String photoUrl;
    private boolean verifiedArtisan;
    private String specialite;
    private String description;

    public User() {
        // Constructeur requis pour Firestore
    }

    public User(String uid, String nom, String email, String role, String telephone, String region, String photoUrl, boolean verifiedArtisan) {
        this.uid = uid;
        this.nom = nom;
        this.email = email;
        this.role = role;
        this.telephone = telephone;
        this.region = region;
        this.photoUrl = photoUrl;
        this.verifiedArtisan = verifiedArtisan;
    }

    public User(String uid, String nom, String email, String role, String telephone, String region, String photoUrl, boolean verifiedArtisan, String specialite, String description) {
        this.uid = uid;
        this.nom = nom;
        this.email = email;
        this.role = role;
        this.telephone = telephone;
        this.region = region;
        this.photoUrl = photoUrl;
        this.verifiedArtisan = verifiedArtisan;
        this.specialite = specialite;
        this.description = description;
    }

    // Getters et Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public boolean isVerifiedArtisan() { return verifiedArtisan; }
    public void setVerifiedArtisan(boolean verifiedArtisan) { this.verifiedArtisan = verifiedArtisan; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
