package com.example.gaminggear.model.admin;

import java.util.List;

public class CouponCondition {
    private String couponId;
    private String code;
    private String type; // "PERCENTAGE", "FIXED_AMOUNT", "FREE_SHIPPING"
    private double discountValue;
    private double minOrderValue;
    private double maxDiscountAmount; // for percentage type
    private long startDate;
    private long endDate;
    private int usageLimit; // total times can be used
    private int usagePerUser; // max times per user
    private int currentUsageCount;
    private boolean isActive;
    private String description;
    private List<String> applicableCategories; // null = all categories
    private List<String> applicableProducts; // null = all products
    private String userType; // "ALL", "NEW", "LOYAL", "VIP"

    public CouponCondition() {
    }

    public CouponCondition(String couponId, String code, String type, double discountValue, 
                          double minOrderValue, long startDate, long endDate, int usageLimit, 
                          int usagePerUser, String description) {
        this.couponId = couponId;
        this.code = code;
        this.type = type;
        this.discountValue = discountValue;
        this.minOrderValue = minOrderValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.usageLimit = usageLimit;
        this.usagePerUser = usagePerUser;
        this.description = description;
        this.isActive = true;
        this.currentUsageCount = 0;
        this.userType = "ALL";
    }

    public boolean isValid() {
        long now = System.currentTimeMillis();
        return isActive && 
               now >= startDate && 
               now <= endDate && 
               (usageLimit == -1 || currentUsageCount < usageLimit);
    }

    // Getters and Setters
    public String getCouponId() { return couponId; }
    public void setCouponId(String couponId) { this.couponId = couponId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getDiscountValue() { return discountValue; }
    public void setDiscountValue(double discountValue) { this.discountValue = discountValue; }

    public double getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(double minOrderValue) { this.minOrderValue = minOrderValue; }

    public double getMaxDiscountAmount() { return maxDiscountAmount; }
    public void setMaxDiscountAmount(double maxDiscountAmount) { this.maxDiscountAmount = maxDiscountAmount; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getEndDate() { return endDate; }
    public void setEndDate(long endDate) { this.endDate = endDate; }

    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }

    public int getUsagePerUser() { return usagePerUser; }
    public void setUsagePerUser(int usagePerUser) { this.usagePerUser = usagePerUser; }

    public int getCurrentUsageCount() { return currentUsageCount; }
    public void setCurrentUsageCount(int currentUsageCount) { this.currentUsageCount = currentUsageCount; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getApplicableCategories() { return applicableCategories; }
    public void setApplicableCategories(List<String> applicableCategories) { this.applicableCategories = applicableCategories; }

    public List<String> getApplicableProducts() { return applicableProducts; }
    public void setApplicableProducts(List<String> applicableProducts) { this.applicableProducts = applicableProducts; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}
