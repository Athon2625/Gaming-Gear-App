package com.example.gaminggear.features.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gaminggear.databinding.FragmentAdminStatsBinding;

import java.text.NumberFormat;
import java.util.Locale;

public class AdminStatsFragment extends Fragment {

    private FragmentAdminStatsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loadStatistics();
    }

    private void loadStatistics() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        
        // Get real statistics from repositories
        var orderRepo = com.example.gaminggear.repository.admin.AdminOrderRepository.getInstance();
        var productRepo = com.example.gaminggear.repository.admin.AdminProductRepository.getInstance();
        var userRepo = com.example.gaminggear.repository.admin.AdminUserRepository.getInstance();
        var couponRepo = com.example.gaminggear.repository.admin.AdminCouponRepository.getInstance();
        var reviewRepo = com.example.gaminggear.repository.admin.AdminReviewRepository.getInstance();
        
        // Order stats
        var orderStats = orderRepo.getOrderStatistics();
        double revenue = orderRepo.getTotalRevenue();
        int totalOrders = orderRepo.getAllOrders().size();
        int pendingOrders = orderStats.getOrDefault("Pending", 0);
        
        binding.tvTotalRevenue.setText(formatter.format(revenue));
        binding.tvTotalOrders.setText(String.valueOf(totalOrders));
        binding.tvPendingOrders.setText(pendingOrders + " orders pending");
        
        // Product stats
        int totalProducts = productRepo.getAllProducts().size();
        binding.tvTotalProducts.setText(String.valueOf(totalProducts));
        
        // User stats
        var userStats = userRepo.getUserTypeStatistics();
        int totalUsers = userRepo.getAllUsers().size();
        int newUsers = userStats.getOrDefault("NEW", 0);
        int vipUsers = userStats.getOrDefault("VIP", 0);
        
        binding.tvTotalUsers.setText(String.valueOf(totalUsers));
        binding.tvNewUsers.setText(newUsers + " new, " + vipUsers + " VIP");
        
        // Review stats
        var reviewStats = reviewRepo.getReviewStatistics();
        int pendingReviews = reviewStats.getOrDefault("PENDING", 0);
        int reportedReviews = reviewStats.getOrDefault("REPORTED", 0);
        
        binding.tvLowStockProducts.setText(pendingReviews + " reviews pending");
        
        // Coupon stats
        int activeCoupons = couponRepo.getActiveCoupons().size();
        binding.tvActiveCoupons.setText(activeCoupons + " coupons active");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
