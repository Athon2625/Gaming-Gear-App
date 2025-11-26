package com.example.gaminggear.model;

public class Comment {
    private String id;
    private String productId;
    private String userId;
    private String userName;
    private String userAvatar;
    private String text;
    private long createdAt;
    private String parentCommentId; // For replies
    private int replyCount;

    public Comment() {
        // Required empty constructor for Firestore
    }

    public Comment(String productId, String userId, String userName, String text) {
        this.productId = productId;
        this.userId = userId;
        this.userName = userName;
        this.text = text;
        this.createdAt = System.currentTimeMillis();
        this.replyCount = 0;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getParentCommentId() {
        return parentCommentId;
    }

    public void setParentCommentId(String parentCommentId) {
        this.parentCommentId = parentCommentId;
    }

    public int getReplyCount() {
        return replyCount;
    }

    public void setReplyCount(int replyCount) {
        this.replyCount = replyCount;
    }

    public boolean isReply() {
        return parentCommentId != null && !parentCommentId.isEmpty();
    }
}
