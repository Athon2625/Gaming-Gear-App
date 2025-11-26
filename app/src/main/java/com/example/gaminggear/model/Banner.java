package com.example.gaminggear.model;

public class Banner {
    private String id;
    private String imageUrl;
    private String title;
    private String link; // Optional: Link to product/category when banner is clicked
    private int displayOrder;
    private boolean active;

    public Banner() {
        // Required empty constructor for Firestore
    }

    public Banner(String id, String imageUrl) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.active = true;
        this.displayOrder = 0;
    }

    public Banner(String id, String imageUrl, String title, String link) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.title = title;
        this.link = link;
        this.active = true;
        this.displayOrder = 0;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
