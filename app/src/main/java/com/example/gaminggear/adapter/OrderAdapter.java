package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gaminggear.R;
import com.example.gaminggear.model.Order;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orders = new ArrayList<>();
    private OnOrderClickListener listener;
    
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(Context context, OnOrderClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        
        private MaterialCardView cardOrder;
        private TextView tvOrderId;
        private TextView tvOrderDate;
        private TextView tvOrderTotal;
        private TextView tvItemCount;
        private Chip chipStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            cardOrder = itemView.findViewById(R.id.cardOrder);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvItemCount = itemView.findViewById(R.id.tvItemCount);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }

        public void bind(Order order) {
            // Order ID
            tvOrderId.setText("Đơn hàng #" + order.getId().substring(0, Math.min(8, order.getId().length())));
            
            // Order Date
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvOrderDate.setText(sdf.format(new Date(order.getCreatedAt())));
            
            // Total
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            tvOrderTotal.setText(formatter.format(order.getTotal()) + "đ");
            
            // Item count
            int itemCount = order.getItems() != null ? order.getItems().size() : 0;
            tvItemCount.setText(itemCount + " sản phẩm");
            
            // Status
            String status = order.getStatus();
            chipStatus.setText(getStatusText(status));
            chipStatus.setChipBackgroundColorResource(getStatusColor(status));
            chipStatus.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            
            // Click listener
            cardOrder.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });
        }
        
        private String getStatusText(String status) {
            switch (status) {
                case "PENDING": return "Chờ xác nhận";
                case "CONFIRMED": return "Đã xác nhận";
                case "SHIPPING": return "Đang giao";
                case "DELIVERED": return "Đã giao";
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
    }
}
