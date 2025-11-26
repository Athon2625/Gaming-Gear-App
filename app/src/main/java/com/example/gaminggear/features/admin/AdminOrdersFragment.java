package com.example.gaminggear.features.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.R;
import com.example.gaminggear.adapter.admin.AdminOrderAdapter;
import com.example.gaminggear.databinding.FragmentAdminOrdersBinding;
import com.example.gaminggear.model.Order;
import com.example.gaminggear.model.admin.OrderHistory;
import com.example.gaminggear.repository.admin.AdminOrderRepository;
import com.example.gaminggear.utils.AuthManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrdersFragment extends Fragment {

    private FragmentAdminOrdersBinding binding;
    private AdminOrderAdapter orderAdapter;
    private AdminOrderRepository orderRepository;
    private List<Order> allOrders;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orderRepository = AdminOrderRepository.getInstance();
        allOrders = new ArrayList<>();

        setupRecyclerView();
        setupSearch();
        setupStatusFilter();
        loadAllOrders();
    }

    private void setupRecyclerView() {
        orderAdapter = new AdminOrderAdapter(requireContext(), new AdminOrderAdapter.OnAdminOrderActionListener() {
            @Override
            public void onUpdateStatus(Order order) {
                showUpdateStatusDialog(order);
            }

            @Override
            public void onApproveOrder(Order order) {
                approveOrder(order);
            }

            @Override
            public void onCancelOrder(Order order) {
                showCancelDialog(order);
            }

            @Override
            public void onViewHistory(Order order) {
                showOrderHistory(order);
            }

            @Override
            public void onSendNotification(Order order) {
                showSendNotificationDialog(order);
            }
        });
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(orderAdapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrders(s.toString(), binding.spinnerStatus.getSelectedItem().toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupStatusFilter() {
        String[] statuses = {"All", "Pending", "Processing", "Shipped", "Delivered", "Cancelled"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_dropdown_item, statuses);
        binding.spinnerStatus.setAdapter(adapter);
        
        binding.spinnerStatus.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filterOrders(binding.etSearch.getText().toString(), statuses[position]);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void filterOrders(String query, String status) {
        List<Order> filtered = new ArrayList<>();
        
        for (Order order : allOrders) {
            boolean matchesQuery = query.trim().isEmpty() || 
                order.getOrderId().toLowerCase().contains(query.toLowerCase()) ||
                order.getUserId().toLowerCase().contains(query.toLowerCase());
                
            boolean matchesStatus = status.equals("All") || order.getStatus().equals(status);
            
            if (matchesQuery && matchesStatus) {
                filtered.add(order);
            }
        }
        
        orderAdapter.setOrders(filtered);
        binding.tvOrderCount.setText("Found: " + filtered.size() + " orders");
    }

    private void loadAllOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        allOrders = orderRepository.getAllOrders();
        
        binding.progressBar.setVisibility(View.GONE);
        
        if (allOrders != null && !allOrders.isEmpty()) {
            orderAdapter.setOrders(allOrders);
            binding.tvOrderCount.setText("Total: " + allOrders.size() + " orders");
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvOrders.setVisibility(View.VISIBLE);
        } else {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvOrders.setVisibility(View.GONE);
        }
    }

    private void showUpdateStatusDialog(Order order) {
        String[] statuses = {"Pending", "Processing", "Shipped", "Delivered", "Cancelled"};
        
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Update Order Status")
            .setItems(statuses, (dialog, which) -> {
                String newStatus = statuses[which];
                String adminEmail = AuthManager.getAdminEmail(requireContext());
                
                if (orderRepository.updateOrderStatus(order.getOrderId(), newStatus, 
                    adminEmail, "Status updated by admin", "")) {
                    Toast.makeText(requireContext(), "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                    loadAllOrders();
                }
            })
            .show();
    }

    private void approveOrder(Order order) {
        String adminEmail = AuthManager.getAdminEmail(requireContext());
        
        if (orderRepository.approveOrder(order.getOrderId(), adminEmail)) {
            Toast.makeText(requireContext(), "Order approved", Toast.LENGTH_SHORT).show();
            orderRepository.sendNotificationToCustomer(order.getOrderId(), 
                "Your order has been approved and is now processing.");
            loadAllOrders();
        }
    }

    private void showCancelDialog(Order order) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_cancel_reason, null);
        TextInputEditText etReason = dialogView.findViewById(R.id.etCancelReason);
        
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Cancel Order")
            .setMessage("Order: " + order.getOrderId())
            .setView(dialogView)
            .setPositiveButton("Cancel Order", (dialog, which) -> {
                String reason = etReason.getText().toString().trim();
                if (reason.isEmpty()) {
                    reason = "Cancelled by admin";
                }
                
                String adminEmail = AuthManager.getAdminEmail(requireContext());
                if (orderRepository.cancelOrder(order.getOrderId(), adminEmail, reason)) {
                    Toast.makeText(requireContext(), "Order cancelled", Toast.LENGTH_SHORT).show();
                    orderRepository.sendNotificationToCustomer(order.getOrderId(), 
                        "Your order has been cancelled. Reason: " + reason);
                    loadAllOrders();
                }
            })
            .setNegativeButton("Back", null)
            .show();
    }

    private void showOrderHistory(Order order) {
        List<OrderHistory> history = orderRepository.getOrderHistory(order.getOrderId());
        
        if (history.isEmpty()) {
            Toast.makeText(requireContext(), "No history available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        StringBuilder historyText = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        
        for (OrderHistory h : history) {
            historyText.append("• ").append(h.getOldStatus()).append(" → ")
                .append(h.getNewStatus()).append("\n")
                .append("  By: ").append(h.getChangedBy()).append("\n")
                .append("  Time: ").append(dateFormat.format(new Date(h.getTimestamp()))).append("\n")
                .append("  Reason: ").append(h.getReason()).append("\n\n");
        }
        
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Order History")
            .setMessage(historyText.toString())
            .setPositiveButton("Close", null)
            .show();
    }

    private void showSendNotificationDialog(Order order) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_send_notification, null);
        TextInputEditText etMessage = dialogView.findViewById(R.id.etNotificationMessage);
        
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Send Notification")
            .setMessage("To: User " + order.getUserId())
            .setView(dialogView)
            .setPositiveButton("Send", (dialog, which) -> {
                String message = etMessage.getText().toString().trim();
                if (!message.isEmpty()) {
                    orderRepository.sendNotificationToCustomer(order.getOrderId(), message);
                    Toast.makeText(requireContext(), "Notification sent", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
