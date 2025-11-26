package com.example.gaminggear.repository.admin;

import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.model.Order;
import com.example.gaminggear.model.admin.OrderHistory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AdminOrderRepository {
    private static AdminOrderRepository instance;
    private static final Map<String, Order> orders = new HashMap<>();
    private static final Map<String, List<OrderHistory>> orderHistories = new HashMap<>();
    
    public static AdminOrderRepository getInstance() {
        if (instance == null) {
            instance = new AdminOrderRepository();
            initMockData();
        }
        return instance;
    }

    private static void initMockData() {
        if (!orders.isEmpty()) return;
        
        // Create mock orders
        for (int i = 1; i <= 10; i++) {
            Order order = new Order();
            order.setOrderId("order_" + i);
            order.setUserId("user_" + ((i % 5) + 1));
            order.setSubtotal(500000 + (i * 100000));
            order.setShippingFee(30000);
            order.setTotal(order.getSubtotal() + order.getShippingFee());
            
            String[] statuses = {"Pending", "Processing", "Shipped", "Delivered", "Cancelled"};
            order.setStatus(statuses[i % statuses.length]);
            
            order.setPaymentMethod(i % 2 == 0 ? "COD" : "BANKING");
            
            // Create mock items for this order
            List<CartItem> items = new ArrayList<>();
            int numItems = (i % 3) + 1;
            for (int j = 0; j < numItems; j++) {
                CartItem item = new CartItem(
                    order.getUserId(),
                    "product_" + j,
                    "Gaming Product " + (j + 1),
                    "https://example.com/image.jpg",
                    200000 + (j * 50000),
                    1
                );
                items.add(item);
            }
            order.setItems(items);
            order.setCreatedAt(System.currentTimeMillis() - (i * 3600000)); // Different timestamps
            
            orders.put(order.getOrderId(), order);
            orderHistories.put(order.getOrderId(), new ArrayList<>());
        }
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> filtered = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getStatus().equals(status)) {
                filtered.add(order);
            }
        }
        return filtered;
    }

    public Order getOrderById(String orderId) {
        return orders.get(orderId);
    }

    public boolean updateOrderStatus(String orderId, String newStatus, String adminEmail, String reason, String note) {
        Order order = orders.get(orderId);
        if (order != null) {
            String oldStatus = order.getStatus();
            order.setStatus(newStatus);
            
            // Add to history
            OrderHistory history = new OrderHistory(
                "hist_" + UUID.randomUUID().toString().substring(0, 8),
                orderId, oldStatus, newStatus, adminEmail, reason,
                System.currentTimeMillis(), note
            );
            
            List<OrderHistory> histories = orderHistories.getOrDefault(orderId, new ArrayList<>());
            histories.add(history);
            orderHistories.put(orderId, histories);
            
            return true;
        }
        return false;
    }

    public boolean approveOrder(String orderId, String adminEmail) {
        return updateOrderStatus(orderId, "Processing", adminEmail, "Order approved by admin", "");
    }

    public boolean cancelOrder(String orderId, String adminEmail, String reason) {
        return updateOrderStatus(orderId, "Cancelled", adminEmail, "Cancelled by admin", reason);
    }

    public List<OrderHistory> getOrderHistory(String orderId) {
        return orderHistories.getOrDefault(orderId, new ArrayList<>());
    }

    public Map<String, Integer> getOrderStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("Pending", 0);
        stats.put("Processing", 0);
        stats.put("Shipped", 0);
        stats.put("Delivered", 0);
        stats.put("Cancelled", 0);
        
        for (Order order : orders.values()) {
            String status = order.getStatus();
            stats.put(status, stats.getOrDefault(status, 0) + 1);
        }
        
        return stats;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Order order : orders.values()) {
            if (!order.getStatus().equals("Cancelled")) {
                total += order.getTotalAmount();
            }
        }
        return total;
    }

    public List<Order> searchOrders(String query) {
        List<Order> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Order order : orders.values()) {
            if (order.getOrderId().toLowerCase().contains(lowerQuery) || 
                order.getUserId().toLowerCase().contains(lowerQuery)) {
                results.add(order);
            }
        }
        return results;
    }

    // Notification simulation
    public boolean sendNotificationToCustomer(String orderId, String message) {
        Order order = orders.get(orderId);
        if (order != null) {
            // In real app, this would send push notification or email
            android.util.Log.d("AdminOrderRepo", "Notification sent to user " + order.getUserId() + ": " + message);
            return true;
        }
        return false;
    }
}
