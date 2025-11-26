package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.repository.CartRepository;

import java.util.List;

public class CartViewModel extends ViewModel {
    private CartRepository cartRepository;
    private MutableLiveData<Double> cartTotal;
    private MutableLiveData<Integer> cartItemCount;

    public CartViewModel() {
        cartRepository = new CartRepository();
        cartTotal = new MutableLiveData<>(0.0);
        cartItemCount = new MutableLiveData<>(0);
    }

    public LiveData<List<CartItem>> getCartItems(String userId) {
        return cartRepository.getCartItems(userId);
    }

    public LiveData<String> addToCart(CartItem cartItem) {
        return cartRepository.addToCart(cartItem);
    }

    public LiveData<String> updateCartItemQuantity(String cartItemId, int quantity) {
        return cartRepository.updateCartItemQuantity(cartItemId, quantity);
    }

    public LiveData<String> removeFromCart(String cartItemId) {
        return cartRepository.removeFromCart(cartItemId);
    }

    public LiveData<String> clearCart(String userId) {
        return cartRepository.clearCart(userId);
    }

    public void calculateCartTotal(List<CartItem> cartItems) {
        double total = 0;
        int count = 0;
        if (cartItems != null) {
            for (CartItem item : cartItems) {
                total += item.getSubtotal();
                count += item.getQuantity();
            }
        }
        cartTotal.setValue(total);
        cartItemCount.setValue(count);
    }

    public LiveData<Double> getCartTotal() {
        return cartTotal;
    }

    public LiveData<Integer> getCartItemCount() {
        return cartItemCount;
    }
}
