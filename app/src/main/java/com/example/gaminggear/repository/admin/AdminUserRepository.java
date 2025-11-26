package com.example.gaminggear.repository.admin;

import com.example.gaminggear.model.User;
import com.example.gaminggear.model.admin.UserStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AdminUserRepository {
    private static AdminUserRepository instance;
    private static final Map<String, User> users = new HashMap<>();
    private static final Map<String, UserStatus> userStatuses = new HashMap<>();
    
    public static AdminUserRepository getInstance() {
        if (instance == null) {
            instance = new AdminUserRepository();
            initMockData();
        }
        return instance;
    }

    private static void initMockData() {
        if (!users.isEmpty()) return;
        
        Random random = new Random();
        long now = System.currentTimeMillis();
        
        // Create mock users
        for (int i = 1; i <= 15; i++) {
            String userId = "user_" + i;
            String name = "User " + i;
            String email = "user" + i + "@example.com";
            
            User user = new User(userId, name, email);
            user.setPhone("090000000" + i);
            users.put(userId, user);
            
            // Create user status
            int totalOrders = random.nextInt(20);
            double totalSpent = totalOrders * (500000 + random.nextDouble() * 2000000);
            long registeredDate = now - (random.nextInt(365) * 24L * 60 * 60 * 1000);
            long lastOrderDate = totalOrders > 0 ? now - (random.nextInt(30) * 24L * 60 * 60 * 1000) : 0;
            
            UserStatus status = new UserStatus(userId, false, "REGULAR", totalOrders, 
                                              totalSpent, lastOrderDate, registeredDate);
            status.calculateUserType();
            userStatuses.put(userId, status);
        }
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public List<User> getUsersByType(String userType) {
        List<User> filtered = new ArrayList<>();
        for (User user : users.values()) {
            UserStatus status = userStatuses.get(user.getUid());
            if (status != null && status.getUserType().equals(userType)) {
                filtered.add(user);
            }
        }
        return filtered;
    }

    public User getUserById(String userId) {
        return users.get(userId);
    }

    public UserStatus getUserStatus(String userId) {
        return userStatuses.get(userId);
    }

    public boolean lockUser(String userId, String reason, String adminEmail) {
        UserStatus status = userStatuses.get(userId);
        if (status != null && !status.isLocked()) {
            status.setLocked(true);
            status.setLockReason(reason);
            status.setLockedBy(adminEmail);
            status.setLockedAt(System.currentTimeMillis());
            return true;
        }
        return false;
    }

    public boolean unlockUser(String userId) {
        UserStatus status = userStatuses.get(userId);
        if (status != null && status.isLocked()) {
            status.setLocked(false);
            status.setLockReason(null);
            status.setLockedBy(null);
            status.setLockedAt(0);
            return true;
        }
        return false;
    }

    public boolean resetPassword(String userId, String newPassword) {
        User user = users.get(userId);
        if (user != null) {
            // In real app, this would update Firebase Authentication
            android.util.Log.d("AdminUserRepo", "Password reset for user: " + userId);
            return true;
        }
        return false;
    }

    public Map<String, Integer> getUserTypeStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("NEW", 0);
        stats.put("REGULAR", 0);
        stats.put("LOYAL", 0);
        stats.put("VIP", 0);
        
        for (UserStatus status : userStatuses.values()) {
            String type = status.getUserType();
            stats.put(type, stats.getOrDefault(type, 0) + 1);
        }
        
        return stats;
    }

    public List<User> searchUsers(String query) {
        List<User> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (User user : users.values()) {
            if (user.getName().toLowerCase().contains(lowerQuery) || 
                user.getEmail().toLowerCase().contains(lowerQuery) ||
                (user.getPhone() != null && user.getPhone().contains(query))) {
                results.add(user);
            }
        }
        return results;
    }
}
