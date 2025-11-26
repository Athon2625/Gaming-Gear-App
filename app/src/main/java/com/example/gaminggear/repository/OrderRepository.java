package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.model.Order;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private static final String TAG = "OrderRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private FirebaseFirestore firestore;

    public OrderRepository() {
        if (!USE_MOCK_DATA) {
            try {
                firestore = FirebaseFirestore.getInstance();
                Log.d(TAG, "Firestore initialized");
            } catch (Exception e) {
                Log.e(TAG, "Firestore init failed: " + e.getMessage());
                firestore = null;
            }
        }
    }

    public LiveData<String> createOrder(Order order) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        String orderId = firestore.collection(Constants.COLLECTION_ORDERS).document().getId();
        order.setId(orderId);
        order.setCreatedAt(System.currentTimeMillis());
        
        firestore.collection(Constants.COLLECTION_ORDERS)
            .document(orderId)
            .set(order)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Order created successfully: " + orderId);
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error creating order: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public LiveData<List<Order>> getUserOrders(String userId) {
        MutableLiveData<List<Order>> ordersData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            ordersData.setValue(new ArrayList<>());
            return ordersData;
        }
        
        if (firestore == null) {
            ordersData.setValue(new ArrayList<>());
            return ordersData;
        }
        
        firestore.collection(Constants.COLLECTION_ORDERS)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Order> orders = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Order order = document.toObject(Order.class);
                    orders.add(order);
                }
                Log.d(TAG, "Loaded " + orders.size() + " orders for user " + userId);
                ordersData.setValue(orders);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading orders: " + e.getMessage());
                ordersData.setValue(new ArrayList<>());
            });
        
        return ordersData;
    }

    public LiveData<Order> getOrderById(String orderId) {
        MutableLiveData<Order> orderData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            orderData.setValue(null);
            return orderData;
        }
        
        if (firestore == null) {
            orderData.setValue(null);
            return orderData;
        }
        
        firestore.collection(Constants.COLLECTION_ORDERS)
            .document(orderId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    orderData.setValue(documentSnapshot.toObject(Order.class));
                } else {
                    orderData.setValue(null);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading order: " + e.getMessage());
                orderData.setValue(null);
            });
        
        return orderData;
    }

    public LiveData<String> cancelOrder(String orderId, String cancelReason) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_ORDERS)
            .document(orderId)
            .update("status", Constants.ORDER_STATUS_CANCELLED, 
                    "cancelReason", cancelReason,
                    "updatedAt", System.currentTimeMillis())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Order cancelled successfully: " + orderId);
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error cancelling order: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }
}
