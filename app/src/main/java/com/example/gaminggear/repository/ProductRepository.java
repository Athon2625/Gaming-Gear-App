package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.data.MockDataSource;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.model.Review;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    private static final String TAG = "ProductRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private MockDataSource mockDataSource;
    private FirebaseFirestore firestore;

    public ProductRepository() {
        if (USE_MOCK_DATA) {
            mockDataSource = MockDataSource.getInstance();
        } else {
            try {
                firestore = FirebaseFirestore.getInstance();
                Log.d(TAG, "Firestore initialized");
            } catch (Exception e) {
                Log.e(TAG, "Firestore init failed: " + e.getMessage());
                firestore = null;
            }
        }
    }

    public LiveData<List<Product>> getAllProducts() {
        MutableLiveData<List<Product>> productsData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            productsData.setValue(mockDataSource.getAllProducts());
            return productsData;
        }
        
        if (firestore == null) {
            Log.e(TAG, "Firestore is null, falling back to mock data");
            productsData.setValue(MockDataSource.getInstance().getAllProducts());
            return productsData;
        }
        
        // Firebase Firestore
        firestore.collection(Constants.COLLECTION_PRODUCTS)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Product> products = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Product product = document.toObject(Product.class);
                    product.setId(document.getId()); // CRITICAL: Set ID from Firestore document
                    products.add(product);
                }
                Log.d(TAG, "Loaded " + products.size() + " products from Firestore");
                productsData.setValue(products);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading products: " + e.getMessage());
                productsData.setValue(new ArrayList<>());
            });
        
        return productsData;
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        MutableLiveData<List<Product>> productsData = new MutableLiveData<>();
        
        Log.d(TAG, "📥 getProductsByCategory called with: " + category);
        
        if (USE_MOCK_DATA) {
            Log.d(TAG, "Using MOCK data for category: " + category);
            productsData.setValue(mockDataSource.getProductsByCategory(category));
            return productsData;
        }
        
        if (firestore == null) {
            Log.e(TAG, "Firestore is null, using mock data");
            productsData.setValue(MockDataSource.getInstance().getProductsByCategory(category));
            return productsData;
        }
        
        Log.d(TAG, "🔍 Querying Firestore: collection(products).whereEqualTo('category', '" + category + "')");
        
        firestore.collection(Constants.COLLECTION_PRODUCTS)
            .whereEqualTo("category", category)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Product> products = new ArrayList<>();
                Log.d(TAG, "✅ Query successful, found " + queryDocumentSnapshots.size() + " documents");
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Product product = document.toObject(Product.class);
                    product.setId(document.getId());
                    products.add(product);
                    Log.d(TAG, "  - Product: " + product.getName() + " (category: " + product.getCategory() + ")");
                }
                
                Log.d(TAG, "📦 Returning " + products.size() + " products for category: " + category);
                productsData.setValue(products);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Error loading category products: " + e.getMessage(), e);
                productsData.setValue(new ArrayList<>());
            });
        
        return productsData;
    }

    public LiveData<Product> getProductById(String productId) {
        MutableLiveData<Product> productData = new MutableLiveData<>();
        
        Log.d(TAG, "🔍 getProductById called with ID: " + productId);
        
        if (USE_MOCK_DATA) {
            Log.d(TAG, "Using MOCK data");
            productData.setValue(mockDataSource.getProductById(productId));
            return productData;
        }
        
        if (firestore == null) {
            Log.w(TAG, "⚠️ Firestore is NULL, using mock data");
            productData.setValue(MockDataSource.getInstance().getProductById(productId));
            return productData;
        }
        
        Log.d(TAG, "📡 Querying Firestore for product ID: " + productId);
        firestore.collection(Constants.COLLECTION_PRODUCTS)
            .document(productId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                Log.d(TAG, "✅ Firestore query successful");
                if (documentSnapshot.exists()) {
                    Log.d(TAG, "✅ Document EXISTS for ID: " + productId);
                    Product product = documentSnapshot.toObject(Product.class);
                    if (product != null) {
                        product.setId(documentSnapshot.getId());
                        Log.d(TAG, "✅ Product parsed: " + product.getName());
                        Log.d(TAG, "  - ID: " + product.getId());
                        Log.d(TAG, "  - Price: " + product.getPrice());
                        Log.d(TAG, "  - Stock: " + product.getStock());
                    } else {
                        Log.e(TAG, "❌ Product is NULL after toObject()");
                    }
                    productData.setValue(product);
                } else {
                    Log.e(TAG, "❌ Document DOES NOT EXIST for ID: " + productId);
                    Log.e(TAG, "❌ Check if product ID is correct in Firestore");
                    productData.setValue(null);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Firestore query FAILED: " + e.getMessage(), e);
                productData.setValue(null);
            });
        
        return productData;
    }

    public LiveData<List<Product>> searchProducts(String query) {
        MutableLiveData<List<Product>> productsData = new MutableLiveData<>();
        
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        
        String searchQuery = query.toLowerCase().trim();
        
        if (USE_MOCK_DATA) {
            List<Product> allProducts = mockDataSource.getAllProducts();
            List<Product> results = filterProducts(allProducts, searchQuery);
            productsData.setValue(results);
            return productsData;
        }
        
        // Firestore doesn't support full-text search natively
        // Load all products and filter client-side
        getAllProducts().observeForever(allProducts -> {
            if (allProducts != null) {
                List<Product> results = filterProducts(allProducts, searchQuery);
                productsData.setValue(results);
            }
        });
        
        return productsData;
    }
    
    private List<Product> filterProducts(List<Product> products, String query) {
        List<Product> results = new ArrayList<>();
        for (Product product : products) {
            if (matchesSearch(product, query)) {
                results.add(product);
            }
        }
        return results;
    }
    
    private boolean matchesSearch(Product product, String query) {
        // Search in name
        if (product.getName() != null && product.getName().toLowerCase().contains(query)) {
            return true;
        }
        // Search in description
        if (product.getDescription() != null && product.getDescription().toLowerCase().contains(query)) {
            return true;
        }
        // Search in brand
        if (product.getBrand() != null && product.getBrand().toLowerCase().contains(query)) {
            return true;
        }
        // Search in category
        if (product.getCategory() != null && product.getCategory().toLowerCase().contains(query)) {
            return true;
        }
        // Search in tech specs
        if (product.getTechSpecs() != null) {
            for (String spec : product.getTechSpecs()) {
                if (spec != null && spec.toLowerCase().contains(query)) {
                    return true;
                }
            }
        }
        return false;
    }

    public LiveData<List<Product>> getFeaturedProducts() {
        MutableLiveData<List<Product>> productsData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            productsData.setValue(mockDataSource.getFeaturedProducts());
            return productsData;
        }
        
        if (firestore == null) {
            productsData.setValue(MockDataSource.getInstance().getFeaturedProducts());
            return productsData;
        }
        
        firestore.collection(Constants.COLLECTION_PRODUCTS)
            .whereEqualTo("featured", true)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Product> products = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Product product = document.toObject(Product.class);
                    product.setId(document.getId()); // CRITICAL: Set ID from Firestore document
                    products.add(product);
                }
                productsData.setValue(products);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading featured products: " + e.getMessage());
                productsData.setValue(new ArrayList<>());
            });
        
        return productsData;
    }

    public LiveData<List<Review>> getProductReviews(String productId) {
        MutableLiveData<List<Review>> reviewsData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            reviewsData.setValue(mockDataSource.getReviewsForProduct(productId));
            return reviewsData;
        }
        
        if (firestore == null) {
            reviewsData.setValue(MockDataSource.getInstance().getReviewsForProduct(productId));
            return reviewsData;
        }
        
        firestore.collection(Constants.COLLECTION_REVIEWS)
            .whereEqualTo("productId", productId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Review> reviews = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    reviews.add(document.toObject(Review.class));
                }
                reviewsData.setValue(reviews);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading reviews: " + e.getMessage());
                reviewsData.setValue(new ArrayList<>());
            });
        
        return reviewsData;
    }

    public LiveData<String> addReview(Review review) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        String reviewId = firestore.collection(Constants.COLLECTION_REVIEWS).document().getId();
        review.setId(reviewId);
        review.setCreatedAt(System.currentTimeMillis());
        
        firestore.collection(Constants.COLLECTION_REVIEWS)
            .document(reviewId)
            .set(review)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Review added successfully");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error adding review: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }
}
