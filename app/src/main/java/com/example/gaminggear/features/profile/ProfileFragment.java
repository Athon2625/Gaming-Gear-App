package com.example.gaminggear.features.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.databinding.FragmentProfileBinding;
import com.example.gaminggear.features.auth.LoginActivity;
import com.example.gaminggear.viewmodel.CartViewModel;
import com.example.gaminggear.utils.FavoritesManager;
import com.example.gaminggear.repository.OrderRepository;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private CartViewModel cartViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        setupViews();
        loadUserProfile();
        loadStats();
    }

    private void setupViews() {
        // Card-based menu click listeners
        binding.cardEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), com.example.gaminggear.features.address.AddressListActivity.class);
            startActivity(intent);
        });

        binding.cardOrderHistory.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), com.example.gaminggear.features.order.OrderHistoryActivity.class);
            startActivity(intent);
        });

        binding.cardSettings.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), com.example.gaminggear.features.settings.SettingsActivity.class);
            startActivity(intent);
        });

        binding.btnLogout.setOnClickListener(v -> handleLogout());
    }

    private void loadUserProfile() {
        com.example.gaminggear.utils.SharedPrefsManager prefsManager = 
            com.example.gaminggear.utils.SharedPrefsManager.getInstance(requireContext());
        
        String userName = prefsManager.getUserName();
        String userEmail = prefsManager.getUserEmail();
        
        binding.tvUserName.setText(userName != null ? userName : "Guest User");
        binding.tvUserEmail.setText(userEmail != null ? userEmail : "");
    }

    private void loadStats() {
        // Get current user ID
        String userId = com.example.gaminggear.utils.SharedPrefsManager.getInstance(requireContext()).getUserId();
        if (userId == null) userId = "guest";

        // Load orders count
        OrderRepository orderRepository = new OrderRepository();
        orderRepository.getUserOrders(userId).observe(getViewLifecycleOwner(), orders -> {
            int ordersCount = orders != null ? orders.size() : 0;
            binding.tvOrdersCount.setText(String.valueOf(ordersCount));
        });

        // Load favorites count
        FavoritesManager favoritesManager = FavoritesManager.getInstance(requireContext());
        int favoritesCount = favoritesManager.getFavorites().size();
        binding.tvFavoritesCount.setText(String.valueOf(favoritesCount));

        // Load cart count
        cartViewModel.getCartItems(userId).observe(getViewLifecycleOwner(), cartItems -> {
            int cartCount = cartItems != null ? cartItems.size() : 0;
            binding.tvCartCount.setText(String.valueOf(cartCount));
        });
    }

    private void handleLogout() {
        // Use AuthManager to logout
        com.example.gaminggear.utils.AuthManager.logout(requireContext());
        
        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
