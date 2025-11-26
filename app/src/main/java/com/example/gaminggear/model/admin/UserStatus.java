package com.example.gaminggear.model.admin;

public class UserStatus {
    private String userId;
    private boolean isLocked;
    private String lockReason;
    private long lockedAt;
    private String lockedBy; // admin email
    private String userType; // "NEW", "LOYAL", "VIP"
    private int totalOrders;
    private double totalSpent;
    private long lastOrderDate;
    private long registeredDate;

    public UserStatus() {
    }

    public UserStatus(String userId, boolean isLocked, String userType, int totalOrders, 
                     double totalSpent, long lastOrderDate, long registeredDate) {
        this.userId = userId;
        this.isLocked = isLocked;
        this.userType = userType;
        this.totalOrders = totalOrders;
        this.totalSpent = totalSpent;
        this.lastOrderDate = lastOrderDate;
        this.registeredDate = registeredDate;
    }

    // Auto-calculate user type based on orders and spending
    public void calculateUserType() {
        if (totalOrders == 0) {
            this.userType = "NEW";
        } else if (totalOrders >= 10 || totalSpent >= 10000000) {
            this.userType = "VIP";
        } else if (totalOrders >= 3 || totalSpent >= 3000000) {
            this.userType = "LOYAL";
        } else {
            this.userType = "REGULAR";
        }
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public String getLockReason() { return lockReason; }
    public void setLockReason(String lockReason) { this.lockReason = lockReason; }

    public long getLockedAt() { return lockedAt; }
    public void setLockedAt(long lockedAt) { this.lockedAt = lockedAt; }

    public String getLockedBy() { return lockedBy; }
    public void setLockedBy(String lockedBy) { this.lockedBy = lockedBy; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { 
        this.totalOrders = totalOrders;
        calculateUserType();
    }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { 
        this.totalSpent = totalSpent;
        calculateUserType();
    }

    public long getLastOrderDate() { return lastOrderDate; }
    public void setLastOrderDate(long lastOrderDate) { this.lastOrderDate = lastOrderDate; }

    public long getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(long registeredDate) { this.registeredDate = registeredDate; }
}
