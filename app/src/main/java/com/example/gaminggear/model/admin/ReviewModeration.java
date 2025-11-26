package com.example.gaminggear.model.admin;

public class ReviewModeration {
    private String reviewId;
    private String productId;
    private String userId;
    private String userName;
    private String content;
    private float rating;
    private long createdAt;
    private String status; // "PENDING", "APPROVED", "REJECTED", "HIDDEN"
    private String moderatedBy; // admin email
    private long moderatedAt;
    private String rejectionReason;
    private boolean isReported;
    private int reportCount;
    private String reportReason;

    public ReviewModeration() {
    }

    public ReviewModeration(String reviewId, String productId, String userId, String userName, 
                          String content, float rating, long createdAt) {
        this.reviewId = reviewId;
        this.productId = productId;
        this.userId = userId;
        this.userName = userName;
        this.content = content;
        this.rating = rating;
        this.createdAt = createdAt;
        this.status = "PENDING";
        this.isReported = false;
        this.reportCount = 0;
    }

    // Getters and Setters
    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getModeratedBy() { return moderatedBy; }
    public void setModeratedBy(String moderatedBy) { this.moderatedBy = moderatedBy; }

    public long getModeratedAt() { return moderatedAt; }
    public void setModeratedAt(long moderatedAt) { this.moderatedAt = moderatedAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public boolean isReported() { return isReported; }
    public void setReported(boolean reported) { isReported = reported; }

    public int getReportCount() { return reportCount; }
    public void setReportCount(int reportCount) { this.reportCount = reportCount; }

    public String getReportReason() { return reportReason; }
    public void setReportReason(String reportReason) { this.reportReason = reportReason; }
}
