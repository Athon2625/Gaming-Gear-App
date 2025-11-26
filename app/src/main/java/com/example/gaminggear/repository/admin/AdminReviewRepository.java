package com.example.gaminggear.repository.admin;

import com.example.gaminggear.model.admin.ReviewModeration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AdminReviewRepository {
    private static AdminReviewRepository instance;
    private static final Map<String, ReviewModeration> reviews = new HashMap<>();
    
    public static AdminReviewRepository getInstance() {
        if (instance == null) {
            instance = new AdminReviewRepository();
            initMockData();
        }
        return instance;
    }

    private static void initMockData() {
        if (!reviews.isEmpty()) return;
        
        Random random = new Random();
        long now = System.currentTimeMillis();
        
        String[] statuses = {"PENDING", "APPROVED", "APPROVED", "APPROVED", "REJECTED", "HIDDEN"};
        String[] contents = {
            "Great product! Highly recommended.",
            "Good quality but a bit expensive.",
            "Not worth the price, disappointed.",
            "Amazing gaming experience!",
            "Fast delivery, product as described.",
            "This is spam content with bad words!!!",
            "Terrible product, waste of money.",
            "Best purchase ever! 5 stars!",
            "Average quality, nothing special.",
            "Excellent build quality and performance."
        };
        
        for (int i = 1; i <= 20; i++) {
            String reviewId = "rev_" + i;
            String productId = "prod_" + (random.nextInt(5) + 1);
            String userId = "user_" + (random.nextInt(10) + 1);
            String userName = "User " + (random.nextInt(10) + 1);
            String content = contents[random.nextInt(contents.length)];
            float rating = 1 + random.nextInt(5);
            long createdAt = now - (random.nextInt(30) * 24L * 60 * 60 * 1000);
            
            ReviewModeration review = new ReviewModeration(reviewId, productId, userId, 
                userName, content, rating, createdAt);
            review.setStatus(statuses[random.nextInt(statuses.length)]);
            
            // Some reviews are reported
            if (random.nextInt(5) == 0) {
                review.setReported(true);
                review.setReportCount(random.nextInt(3) + 1);
                review.setReportReason("Inappropriate content");
            }
            
            if (review.getStatus().equals("REJECTED") || review.getStatus().equals("HIDDEN")) {
                review.setModeratedBy("admin@gmail.com");
                review.setModeratedAt(createdAt + 3600000);
                review.setRejectionReason("Violates community guidelines");
            }
            
            reviews.put(reviewId, review);
        }
    }

    public List<ReviewModeration> getAllReviews() {
        return new ArrayList<>(reviews.values());
    }

    public List<ReviewModeration> getReviewsByStatus(String status) {
        List<ReviewModeration> filtered = new ArrayList<>();
        for (ReviewModeration review : reviews.values()) {
            if (review.getStatus().equals(status)) {
                filtered.add(review);
            }
        }
        return filtered;
    }

    public List<ReviewModeration> getReportedReviews() {
        List<ReviewModeration> reported = new ArrayList<>();
        for (ReviewModeration review : reviews.values()) {
            if (review.isReported()) {
                reported.add(review);
            }
        }
        return reported;
    }

    public ReviewModeration getReviewById(String reviewId) {
        return reviews.get(reviewId);
    }

    public List<ReviewModeration> getReviewsByProduct(String productId) {
        List<ReviewModeration> productReviews = new ArrayList<>();
        for (ReviewModeration review : reviews.values()) {
            if (review.getProductId().equals(productId)) {
                productReviews.add(review);
            }
        }
        return productReviews;
    }

    public boolean approveReview(String reviewId, String adminEmail) {
        ReviewModeration review = reviews.get(reviewId);
        if (review != null) {
            review.setStatus("APPROVED");
            review.setModeratedBy(adminEmail);
            review.setModeratedAt(System.currentTimeMillis());
            return true;
        }
        return false;
    }

    public boolean rejectReview(String reviewId, String adminEmail, String reason) {
        ReviewModeration review = reviews.get(reviewId);
        if (review != null) {
            review.setStatus("REJECTED");
            review.setModeratedBy(adminEmail);
            review.setModeratedAt(System.currentTimeMillis());
            review.setRejectionReason(reason);
            return true;
        }
        return false;
    }

    public boolean hideReview(String reviewId, String adminEmail) {
        ReviewModeration review = reviews.get(reviewId);
        if (review != null) {
            review.setStatus("HIDDEN");
            review.setModeratedBy(adminEmail);
            review.setModeratedAt(System.currentTimeMillis());
            return true;
        }
        return false;
    }

    public boolean deleteReview(String reviewId) {
        if (reviews.containsKey(reviewId)) {
            reviews.remove(reviewId);
            return true;
        }
        return false;
    }

    public Map<String, Integer> getReviewStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("PENDING", 0);
        stats.put("APPROVED", 0);
        stats.put("REJECTED", 0);
        stats.put("HIDDEN", 0);
        stats.put("REPORTED", 0);
        
        for (ReviewModeration review : reviews.values()) {
            String status = review.getStatus();
            stats.put(status, stats.getOrDefault(status, 0) + 1);
            if (review.isReported()) {
                stats.put("REPORTED", stats.get("REPORTED") + 1);
            }
        }
        
        return stats;
    }

    public List<ReviewModeration> searchReviews(String query) {
        List<ReviewModeration> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (ReviewModeration review : reviews.values()) {
            if (review.getContent().toLowerCase().contains(lowerQuery) || 
                review.getUserName().toLowerCase().contains(lowerQuery) ||
                review.getReviewId().toLowerCase().contains(lowerQuery)) {
                results.add(review);
            }
        }
        return results;
    }
}
