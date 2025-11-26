package com.example.gaminggear.features.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.adapter.CartAdapter;
import com.example.gaminggear.databinding.FragmentCartBinding;
import com.example.gaminggear.features.checkout.CheckoutActivity;
import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.CartViewModel;
// Firebase imports commented out - using mock data
// import com.google.firebase.auth.FirebaseAuth;

import java.text.NumberFormat;
import java.util.Locale;

public class CartFragment extends Fragment {

    private FragmentCartBinding binding;
    private CartViewModel cartViewModel;
    private CartAdapter cartAdapter;
    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        
        userId = SharedPrefsManager.getInstance(requireContext()).getUserId();
        if (userId == null) {
            userId = com.example.gaminggear.utils.Constants.GUEST_USER_ID;
        }

        setupViews();
        loadCartItems();
    }

    private void setupViews() {
        cartAdapter = new CartAdapter(requireContext(), new CartAdapter.OnCartItemListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                cartViewModel.updateCartItemQuantity(item.getId(), newQuantity).observe(getViewLifecycleOwner(), result -> {
                    if (result.equals("success")) {
                        loadCartItems();
                    } else {
                        Toast.makeText(requireContext(), result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onRemoveItem(CartItem item) {
                cartViewModel.removeFromCart(item.getId()).observe(getViewLifecycleOwner(), result -> {
                    if (result.equals("success")) {
                        Toast.makeText(requireContext(), "Item removed", Toast.LENGTH_SHORT).show();
                        loadCartItems();
                    } else {
                        Toast.makeText(requireContext(), result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        
        binding.rvCartItems.setAdapter(cartAdapter);
        binding.btnCheckout.setOnClickListener(v -> handleCheckout());
        
        // Handle "Explore Products" button click
        binding.btnExploreProducts.setOnClickListener(v -> {
            // Switch to Home tab
            if (getActivity() != null && getActivity() instanceof com.example.gaminggear.MainActivity) {
                ((com.example.gaminggear.MainActivity) getActivity()).navigateToHomeTab();
            }
        });
    }

    private void loadCartItems() {
        if (userId == null) {
            showEmptyCart();
            return;
        }

        cartViewModel.getCartItems(userId).observe(getViewLifecycleOwner(), cartItems -> {
            if (cartItems != null && !cartItems.isEmpty()) {
                cartAdapter.setCartItems(cartItems);
                binding.layoutEmptyCart.setVisibility(View.GONE);
                binding.rvCartItems.setVisibility(View.VISIBLE);
                binding.btnCheckout.setVisibility(View.VISIBLE);
                
                cartViewModel.calculateCartTotal(cartItems);
                cartViewModel.getCartTotal().observe(getViewLifecycleOwner(), total -> {
                    NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
                    binding.tvTotalAmount.setText(formatter.format(total) + "đ");
                });
            } else {
                showEmptyCart();
            }
        });
    }

    private void showEmptyCart() {
        binding.layoutEmptyCart.setVisibility(View.VISIBLE);
        binding.rvCartItems.setVisibility(View.GONE);
        binding.btnCheckout.setVisibility(View.GONE);
        binding.tvTotalAmount.setText("0đ");
    }

    private void handleCheckout() {
        Intent intent = new Intent(requireContext(), CheckoutActivity.class);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (userId != null) {
            loadCartItems();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
