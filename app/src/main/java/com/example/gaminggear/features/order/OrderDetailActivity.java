package com.example.gaminggear.features.order;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.R;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.adapter.OrderItemAdapter;
import com.example.gaminggear.databinding.ActivityOrderDetailBinding;
import com.example.gaminggear.model.Order;
import com.example.gaminggear.viewmodel.OrderViewModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private ActivityOrderDetailBinding binding;
    private OrderViewModel orderViewModel;
    private String orderId;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getStringExtra("ORDER_ID");
        if (orderId == null) {
            Toast.makeText(this, "Không tìm thấy đơn hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        setupToolbar();
        setupButtons();
        loadOrderDetail();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết đơn hàng");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupButtons() {
        binding.btnCancelOrder.setOnClickListener(v -> showCancelDialog());
    }

    private void loadOrderDetail() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        orderViewModel.getOrderById(orderId).observe(this, order -> {
            binding.progressBar.setVisibility(View.GONE);
            
            if (order != null) {
                currentOrder = order;
                displayOrder(order);
            } else {
                Toast.makeText(this, "Không thể tải thông tin đơn hàng", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayOrder(Order order) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        
        // Order ID
        binding.tvOrderId.setText("Đơn hàng #" + order.getId().substring(0, Math.min(8, order.getId().length())));
        
        // Status
        binding.tvStatus.setText(getStatusText(order.getStatus()));
        binding.tvStatus.setTextColor(getResources().getColor(getStatusColor(order.getStatus())));
        
        // Date
        binding.tvOrderDate.setText(sdf.format(new Date(order.getCreatedAt())));
        
        // Payment method
        String paymentText = order.getPaymentMethod().equals("COD") ? "Thanh toán khi nhận hàng" : "Chuyển khoản ngân hàng";
        binding.tvPaymentMethod.setText(paymentText);
        
        // Address
        if (order.getShippingAddress() != null) {
            binding.tvRecipientName.setText(order.getShippingAddress().getFullName());
            binding.tvRecipientPhone.setText(order.getShippingAddress().getPhone());
            binding.tvShippingAddress.setText(order.getShippingAddress().getFullAddress());
        }
        
        // Items
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            OrderItemAdapter adapter = new OrderItemAdapter(this);
            adapter.setItems(order.getItems());
            binding.rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
            binding.rvOrderItems.setAdapter(adapter);
        }
        
        // Pricing
        binding.tvSubtotal.setText(formatter.format(order.getSubtotal()) + "đ");
        binding.tvShippingFee.setText(formatter.format(order.getShippingFee()) + "đ");
        binding.tvTotal.setText(formatter.format(order.getTotal()) + "đ");
        
        // Cancel button visibility
        String status = order.getStatus();
        if (Constants.ORDER_STATUS_PENDING.equals(status) || Constants.ORDER_STATUS_CONFIRMED.equals(status)) {
            binding.btnCancelOrder.setVisibility(View.VISIBLE);
        } else {
            binding.btnCancelOrder.setVisibility(View.GONE);
        }
        
        // Show cancel reason if order was cancelled
        if (Constants.ORDER_STATUS_CANCELLED.equals(status) && order.getCancelReason() != null) {
            binding.tvCancelReason.setVisibility(View.VISIBLE);
            binding.tvCancelReason.setText("Lý do hủy: " + order.getCancelReason());
        } else {
            binding.tvCancelReason.setVisibility(View.GONE);
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING": return "Chờ xác nhận";
            case "CONFIRMED": return "Đã xác nhận";
            case "SHIPPING": return "Đang giao hàng";
            case "DELIVERED": return "Đã giao hàng";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }

    private int getStatusColor(String status) {
        switch (status) {
            case "PENDING": return R.color.status_pending;
            case "CONFIRMED": return R.color.status_confirmed;
            case "SHIPPING": return R.color.status_shipping;
            case "DELIVERED": return R.color.status_delivered;
            case "CANCELLED": return R.color.status_cancelled;
            default: return R.color.gray;
        }
    }

    private void showCancelDialog() {
        String[] reasons = {
            "Muốn thay đổi sản phẩm",
            "Tìm được giá rẻ hơn",
            "Đổi ý không muốn mua nữa",
            "Thời gian giao hàng quá lâu",
            "Lý do khác"
        };

        new AlertDialog.Builder(this)
            .setTitle("Chọn lý do hủy đơn")
            .setItems(reasons, (dialog, which) -> {
                String cancelReason = reasons[which];
                confirmCancelOrder(cancelReason);
            })
            .setNegativeButton("Đóng", null)
            .show();
    }

    private void confirmCancelOrder(String cancelReason) {
        new AlertDialog.Builder(this)
            .setTitle("Xác nhận hủy đơn")
            .setMessage("Bạn có chắc chắn muốn hủy đơn hàng này?\n\nLý do: " + cancelReason)
            .setPositiveButton("Hủy đơn", (dialog, which) -> {
                cancelOrder(cancelReason);
            })
            .setNegativeButton("Quay lại", null)
            .show();
    }

    private void cancelOrder(String cancelReason) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnCancelOrder.setEnabled(false);

        orderViewModel.cancelOrder(orderId, cancelReason).observe(this, result -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnCancelOrder.setEnabled(true);

            if ("success".equals(result)) {
                Toast.makeText(this, "Đã hủy đơn hàng thành công", Toast.LENGTH_SHORT).show();
                // Reload order detail to update UI
                loadOrderDetail();
            } else {
                Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
