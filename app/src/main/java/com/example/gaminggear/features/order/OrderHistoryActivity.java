package com.example.gaminggear.features.order;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.adapter.OrderAdapter;
import com.example.gaminggear.databinding.ActivityOrderHistoryBinding;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.OrderViewModel;

public class OrderHistoryActivity extends AppCompatActivity {

    private ActivityOrderHistoryBinding binding;
    private OrderViewModel orderViewModel;
    private OrderAdapter orderAdapter;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        userId = SharedPrefsManager.getInstance(this).getUserId();

        setupToolbar();
        setupRecyclerView();
        loadOrders();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Lịch sử đơn hàng");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter(this, order -> {
            // Open order detail
            android.content.Intent intent = new android.content.Intent(this, OrderDetailActivity.class);
            intent.putExtra("ORDER_ID", order.getId());
            startActivity(intent);
        });
        
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        if (userId == null) {
            showEmptyState();
            Toast.makeText(this, "Vui lòng đăng nhập để xem đơn hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        
        orderViewModel.getUserOrders(userId).observe(this, orders -> {
            binding.progressBar.setVisibility(View.GONE);
            
            if (orders != null && !orders.isEmpty()) {
                orderAdapter.setOrders(orders);
                binding.rvOrders.setVisibility(View.VISIBLE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            } else {
                showEmptyState();
            }
        });
    }

    private void showEmptyState() {
        binding.rvOrders.setVisibility(View.GONE);
        binding.layoutEmptyState.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
