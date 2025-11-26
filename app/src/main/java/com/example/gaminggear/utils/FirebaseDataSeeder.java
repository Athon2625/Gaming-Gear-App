package com.example.gaminggear.utils;

import android.app.Activity;
import android.util.Log;
import android.widget.Toast;

import com.example.gaminggear.data.MockDataSource;
import com.example.gaminggear.model.Product;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class to seed Firebase Firestore with sample gaming gear products from MockDataSource
 * This ensures Firebase has the same data (including Unsplash image URLs) as MockDataSource
 */
public class FirebaseDataSeeder {
    private static final String TAG = "FirebaseDataSeeder";
    private FirebaseFirestore db;
    private Activity activity;
    private SeedCallback callback;
    private int successCount = 0;
    private int failCount = 0;
    private int totalProducts = 24; // Updated to match new product count

    public interface SeedCallback {
        void onProductAdded(String productName);
        void onProductFailed(String productName, String error);
        void onComplete(int success, int failed);
    }

    public FirebaseDataSeeder(Activity activity, SeedCallback callback) {
        this.activity = activity;
        this.callback = callback;
        try {
            this.db = FirebaseFirestore.getInstance();
            Log.d(TAG, "Firestore instance obtained");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firestore", e);
            this.db = null;
        }
    }

    public void seedProducts() {
        if (db == null) {
            Toast.makeText(activity, "⚠️ Firestore không khả dụng. Kiểm tra Firebase configuration!", Toast.LENGTH_LONG).show();
            if (callback != null) {
                callback.onComplete(0, totalProducts);
            }
            return;
        }

        Log.d(TAG, "Starting to seed products from MockDataSource...");
        
        // Get all products from MockDataSource (which has Unsplash URLs)
        List<Product> products = MockDataSource.getInstance().getAllProducts();
        totalProducts = products.size();
        
        // Add each product to Firestore
        for (Product product : products) {
            addProductToFirestore(product);
        }
    }
    
    private void addProductToFirestore(Product product) {
        Map<String, Object> productMap = new HashMap<>();
        productMap.put("name", product.getName());
        productMap.put("description", product.getDescription());
        productMap.put("price", product.getPrice());
        productMap.put("category", product.getCategory());
        productMap.put("brand", product.getBrand());
        productMap.put("mainImageUrl", product.getMainImageUrl());
        productMap.put("imageUrls", product.getImageUrls());
        productMap.put("stock", product.getStock());
        productMap.put("rating", product.getRating());
        productMap.put("reviewCount", product.getReviewCount());
        productMap.put("techSpecs", product.getTechSpecs());
        productMap.put("featured", product.isFeatured());
        productMap.put("createdAt", System.currentTimeMillis());

        db.collection("products")
                .document(product.getId())
                .set(productMap)
                .addOnSuccessListener(aVoid -> {
                    successCount++;
                    Log.d(TAG, "Product added: " + product.getName() + " (" + successCount + "/" + totalProducts + ")");
                    if (callback != null) {
                        callback.onProductAdded(product.getName());
                    }
                    checkComplete();
                })
                .addOnFailureListener(e -> {
                    failCount++;
                    Log.e(TAG, "Error adding product: " + product.getName(), e);
                    if (callback != null) {
                        callback.onProductFailed(product.getName(), e.getMessage());
                    }
                    checkComplete();
                });
    }

    private void checkComplete() {
        if (successCount + failCount >= totalProducts) {
            Log.d(TAG, "Seeding complete. Success: " + successCount + ", Failed: " + failCount);
            if (callback != null) {
                callback.onComplete(successCount, failCount);
            }
        }
    }
}
