package com.example.gaminggear.adapter.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gaminggear.R;
import com.example.gaminggear.model.Order;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {
    private Context context;
    private List<Order> orders;
    private OnAdminOrderActionListener listener;

    public interface OnAdminOrderActionListener {
        void onUpdateStatus(Order order);
        void onApproveOrder(Order order);
        void onCancelOrder(Order order);
        void onViewHistory(Order order);
        void onSendNotification(Order order);
    }

    public AdminOrderAdapter(Context context, OnAdminOrderActionListener listener) {
        this.context = context;
        this.orders = new ArrayList<>();
        this.listener = listener;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        holder.tvOrderId.setText("Order #" + order.getOrderId());
        holder.tvUserInfo.setText("User: " + order.getUserId());
        holder.tvTotalAmount.setText(currencyFormat.format(order.getTotalAmount()));
        holder.tvOrderDate.setText(dateFormat.format(new Date(order.getOrderDate())));
        holder.tvItemCount.setText(order.getItems().size() + " items");

        // Status
        holder.tvStatus.setText(order.getStatus());
        switch (order.getStatus()) {
            case "Pending":
                holder.tvStatus.setTextColor(context.getColor(R.color.gaming_text_secondary));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                holder.btnApprove.setVisibility(View.VISIBLE);
                holder.btnCancel.setVisibility(View.VISIBLE);
                break;
            case "Processing":
                holder.tvStatus.setTextColor(context.getColor(R.color.neon_cyan));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_processing);
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.VISIBLE);
                break;
            case "Shipped":
                holder.tvStatus.setTextColor(context.getColor(R.color.neon_purple));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_shipped);
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.GONE);
                break;
            case "Delivered":
                holder.tvStatus.setTextColor(context.getColor(R.color.neon_cyan));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_delivered);
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.GONE);
                break;
            case "Cancelled":
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#FF6B6B"));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.GONE);
                break;
        }

        holder.btnUpdateStatus.setOnClickListener(v -> listener.onUpdateStatus(order));
        holder.btnApprove.setOnClickListener(v -> listener.onApproveOrder(order));
        holder.btnCancel.setOnClickListener(v -> listener.onCancelOrder(order));
        holder.btnHistory.setOnClickListener(v -> listener.onViewHistory(order));
        holder.btnNotify.setOnClickListener(v -> listener.onSendNotification(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardOrder;
        TextView tvOrderId, tvUserInfo, tvTotalAmount, tvOrderDate, tvStatus, tvItemCount;
        Button btnUpdateStatus, btnApprove, btnCancel, btnHistory, btnNotify;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardOrder = itemView.findViewById(R.id.cardOrder);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvUserInfo = itemView.findViewById(R.id.tvUserInfo);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvItemCount = itemView.findViewById(R.id.tvItemCount);
            btnUpdateStatus = itemView.findViewById(R.id.btnUpdateStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnHistory = itemView.findViewById(R.id.btnHistory);
            btnNotify = itemView.findViewById(R.id.btnNotify);
        }
    }
}
