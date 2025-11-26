package com.example.gaminggear.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.utils.AppContextProvider;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class CartRepository {
    private static final String PREFS = "cart_prefs";
    private static final String KEY_CART_PREFIX = "cart_"; // full key: cart_<userId>

    private SharedPreferences prefs;
    private Gson gson;

    public CartRepository() {
        Context ctx = AppContextProvider.getContext();
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    private String keyForUser(String userId) {
        return KEY_CART_PREFIX + userId;
    }

    private List<CartItem> loadLocalCart(String userId) {
        String json = prefs.getString(keyForUser(userId), null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<CartItem>>() {}.getType();
        List<CartItem> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    private void saveLocalCart(String userId, List<CartItem> list) {
        String json = gson.toJson(list);
        prefs.edit().putString(keyForUser(userId), json).apply();
    }

    public LiveData<List<CartItem>> getCartItems(String userId) {
        MutableLiveData<List<CartItem>> cartData = new MutableLiveData<>();
        List<CartItem> list = loadLocalCart(userId);
        cartData.setValue(list);
        return cartData;
    }

    public LiveData<String> addToCart(CartItem cartItem) {
        MutableLiveData<String> result = new MutableLiveData<>();
        try {
            String userId = cartItem.getUserId();
            List<CartItem> list = loadLocalCart(userId);
            // if same product exists, increase quantity
            boolean found = false;
            for (CartItem item : list) {
                if (item.getProductId().equals(cartItem.getProductId())) {
                    item.setQuantity(item.getQuantity() + cartItem.getQuantity());
                    found = true;
                    break;
                }
            }
            if (!found) {
                cartItem.setId(UUID.randomUUID().toString());
                list.add(cartItem);
            }
            saveLocalCart(userId, list);
            result.setValue("success");
        } catch (Exception e) {
            result.setValue("error: " + e.getMessage());
        }
        return result;
    }

    public LiveData<String> updateCartItemQuantity(String cartItemId, int quantity) {
        MutableLiveData<String> result = new MutableLiveData<>();
        try {
            // find item across all users? We require userId but CartViewModel passes id only. We'll search all prefs keys.
            // For simplicity in mock mode, we search through all saved carts and update matching id.
            for (String key : prefs.getAll().keySet()) {
                if (!key.startsWith(KEY_CART_PREFIX)) continue;
                String json = prefs.getString(key, null);
                Type type = new TypeToken<List<CartItem>>() {}.getType();
                List<CartItem> list = gson.fromJson(json, type);
                boolean changed = false;
                if (list != null) {
                    for (CartItem item : list) {
                        if (cartItemId.equals(item.getId())) {
                            item.setQuantity(quantity);
                            changed = true;
                            break;
                        }
                    }
                    if (changed) {
                        prefs.edit().putString(key, gson.toJson(list)).apply();
                        result.setValue("success");
                        return result;
                    }
                }
            }
            result.setValue("error: item not found");
        } catch (Exception e) {
            result.setValue("error: " + e.getMessage());
        }
        return result;
    }

    public LiveData<String> removeFromCart(String cartItemId) {
        MutableLiveData<String> result = new MutableLiveData<>();
        try {
            for (String key : prefs.getAll().keySet()) {
                if (!key.startsWith(KEY_CART_PREFIX)) continue;
                String json = prefs.getString(key, null);
                Type type = new TypeToken<List<CartItem>>() {}.getType();
                List<CartItem> list = gson.fromJson(json, type);
                boolean removed = false;
                if (list != null) {
                    Iterator<CartItem> it = list.iterator();
                    while (it.hasNext()) {
                        CartItem item = it.next();
                        if (cartItemId.equals(item.getId())) {
                            it.remove();
                            removed = true;
                            break;
                        }
                    }
                    if (removed) {
                        prefs.edit().putString(key, gson.toJson(list)).apply();
                        result.setValue("success");
                        return result;
                    }
                }
            }
            result.setValue("error: item not found");
        } catch (Exception e) {
            result.setValue("error: " + e.getMessage());
        }
        return result;
    }

    public LiveData<String> clearCart(String userId) {
        MutableLiveData<String> result = new MutableLiveData<>();
        try {
            saveLocalCart(userId, new ArrayList<>());
            result.setValue("success");
        } catch (Exception e) {
            result.setValue("error: " + e.getMessage());
        }
        return result;
    }

    public String getRawCartJson(String userId) {
        try {
            return prefs.getString(keyForUser(userId), "[]");
        } catch (Exception e) {
            return "[]";
        }
    }
}
