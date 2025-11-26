package com.example.gaminggear.model;

public class PromoCode {
    private String id;
    private String code;
    private double discountPercent;
    private double maxDiscount;
    private double minOrderValue;
    private long validUntil;
    private boolean isActive;
    private int usageLimit;
    private int usageCount;

    public PromoCode() {
        // Required empty constructor for Firestore
    }

    public PromoCode(String code, double discountPercent, double maxDiscount, double minOrderValue, long validUntil) {
        this.code = code.toUpperCase();
        this.discountPercent = discountPercent;
        this.maxDiscount = maxDiscount;
        this.minOrderValue = minOrderValue;
        this.validUntil = validUntil;
        this.isActive = true;
        this.usageLimit = -1; // -1 means unlimited
        this.usageCount = 0;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(double maxDiscount) {
        this.maxDiscount = maxDiscount;
    }

    public double getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(double minOrderValue) {
        this.minOrderValue = minOrderValue;
    }

    public long getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(long validUntil) {
        this.validUntil = validUntil;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }

    // Validation method
    public boolean isValid() {
        if (!isActive) return false;
        if (System.currentTimeMillis() > validUntil) return false;
        if (usageLimit > 0 && usageCount >= usageLimit) return false;
        return true;
    }

    // Calculate discount amount
    public double calculateDiscount(double orderTotal) {
        if (!isValid() || orderTotal < minOrderValue) {
            return 0;
        }
        
        double discount = orderTotal * (discountPercent / 100.0);
        return Math.min(discount, maxDiscount);
    }
}
