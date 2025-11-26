package com.example.gaminggear.model;

import java.util.List;

public class Product {
    private String id;
    private String name;
    private String description;
    private double price;
    private String category; // Mouse, Keyboard, Headset, Screen
    private String brand;
    private List<String> imageUrls;
    private String mainImageUrl;
    private int stock;
    private double rating;
    private int reviewCount;
    private List<String> techSpecs;
    private long createdAt;
    private boolean featured;
    
    // Flash Sale & Discount fields
    private boolean isFlashSale;
    private int discountPercent; // 0-100
    private double oldPrice; // Original price before discount
    
    // GearVN Product Detail fields
    private java.util.Map<String, String> specs; // Tech specs as Map ("CPU": "Intel i9", "RAM": "32GB")
    private List<String> gifts; // List of promotional gifts

    public Product() {
        // Required empty constructor for Firestore
        this.isFlashSale = false;
        this.discountPercent = 0;
        this.oldPrice = 0.0;
    }

    public Product(String id, String name, double price, String category, String mainImageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.mainImageUrl = mainImageUrl;
        this.rating = 0.0;
        this.reviewCount = 0;
        this.stock = 0;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getMainImageUrl() {
        return mainImageUrl;
    }

    public void setMainImageUrl(String mainImageUrl) {
        this.mainImageUrl = mainImageUrl;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public List<String> getTechSpecs() {
        return techSpecs;
    }

    public void setTechSpecs(List<String> techSpecs) {
        this.techSpecs = techSpecs;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
    
    public boolean isFlashSale() {
        return isFlashSale;
    }

    public void setFlashSale(boolean flashSale) {
        isFlashSale = flashSale;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(double oldPrice) {
        this.oldPrice = oldPrice;
    }
    
    // Helper method to calculate discounted price
    public double getDiscountedPrice() {
        if (discountPercent > 0 && discountPercent <= 100) {
            return price * (100 - discountPercent) / 100.0;
        }
        return price;
    }
    
    // Helper method to check if product has discount
    public boolean hasDiscount() {
        return discountPercent > 0 && oldPrice > 0;
    }
    
    public java.util.Map<String, String> getSpecs() {
        return specs;
    }

    public void setSpecs(java.util.Map<String, String> specs) {
        this.specs = specs;
    }

    public List<String> getGifts() {
        return gifts;
    }

    public void setGifts(List<String> gifts) {
        this.gifts = gifts;
    }
    
    // Compatibility methods for admin repository
    public String getProductId() {
        return id;
    }
    
    public void setProductId(String productId) {
        this.id = productId;
    }
    
    public boolean isAvailable() {
        return stock > 0;
    }
    
    public void setAvailable(boolean available) {
        // For admin - if setting to unavailable, set stock to 0
        if (!available && stock > 0) {
            stock = 0;
        } else if (available && stock == 0) {
            stock = 1;
        }
    }
}
