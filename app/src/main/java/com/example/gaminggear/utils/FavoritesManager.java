package com.example.gaminggear.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {
    private static final String PREFS = "favorites_prefs";
    private static final String KEY_PREFIX = "fav_";
    private SharedPreferences prefs;
    private static FavoritesManager instance;

    private FavoritesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static FavoritesManager getInstance(Context context) {
        if (instance == null) instance = new FavoritesManager(context);
        return instance;
    }

    public Set<String> getFavorites() {
        // Đọc tất cả keys bắt đầu với "fav_"
        Set<String> favorites = new HashSet<>();
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith(KEY_PREFIX)) {
                String productId = key.substring(KEY_PREFIX.length());
                favorites.add(productId);
                android.util.Log.d("FavoritesManager", "Found favorite: " + productId);
            }
        }
        android.util.Log.d("FavoritesManager", "getFavorites() returning: " + favorites.size() + " items");
        return favorites;
    }

    public boolean isFavorite(String productId) {
        if (productId == null || productId.isEmpty()) {
            return false;
        }
        boolean result = prefs.getBoolean(KEY_PREFIX + productId, false);
        android.util.Log.d("FavoritesManager", "isFavorite(" + productId + ") = " + result);
        return result;
    }

    public void addFavorite(String productId) {
        if (productId == null || productId.isEmpty()) {
            android.util.Log.w("FavoritesManager", "Cannot add null/empty productId");
            return;
        }
        
        android.util.Log.d("FavoritesManager", "Adding favorite: " + productId);
        
        // Lưu với key riêng biệt cho mỗi product
        boolean success = prefs.edit().putBoolean(KEY_PREFIX + productId, true).commit();
        
        android.util.Log.d("FavoritesManager", "Add success: " + success);
        
        // Verify
        boolean verify = isFavorite(productId);
        android.util.Log.d("FavoritesManager", "Verify after add: " + verify);
    }

    public void removeFavorite(String productId) {
        if (productId == null || productId.isEmpty()) {
            android.util.Log.w("FavoritesManager", "Cannot remove null/empty productId");
            return;
        }
        
        android.util.Log.d("FavoritesManager", "Removing favorite: " + productId);
        
        boolean success = prefs.edit().remove(KEY_PREFIX + productId).commit();
        
        android.util.Log.d("FavoritesManager", "Remove success: " + success);
    }
    
    public void clearAll() {
        prefs.edit().clear().commit();
        android.util.Log.d("FavoritesManager", "Cleared all favorites");
    }
}
