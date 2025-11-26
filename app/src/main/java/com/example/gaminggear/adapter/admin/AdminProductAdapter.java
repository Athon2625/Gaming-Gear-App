package com.example.gaminggear.adapter.admin;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.repository.admin.AdminProductRepository;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ViewHolder> {
    private Context context;
    private List<Product> products;
    private OnAdminProductActionListener listener;
    private AdminProductRepository productRepository;

    public interface OnAdminProductActionListener {
        void onEditProduct(Product product);
        void onDeleteProduct(Product product);
        void onToggleVisibility(Product product);
        void onManageVariants(Product product);
        void onManageInventory(Product product);
    }

    public AdminProductAdapter(Context context, OnAdminProductActionListener listener) {
        this.context = context;
        this.products = new ArrayList<>();
        this.listener = listener;
        this.productRepository = AdminProductRepository.getInstance();
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        holder.tvProductName.setText(product.getName());
        holder.tvProductCategory.setText(product.getCategory());
        holder.tvProductPrice.setText(currencyFormat.format(product.getPrice()));
        holder.tvProductId.setText("ID: " + product.getProductId());
        
        // Stock quantity from variants
        int totalStock = productRepository.getTotalStock(product.getProductId());
        holder.tvStock.setText("Stock: " + totalStock);
        
        // Visibility status
        if (product.isAvailable()) {
            holder.tvStatus.setText("Visible");
            holder.tvStatus.setTextColor(context.getColor(R.color.neon_cyan));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_active);
        } else {
            holder.tvStatus.setText("Hidden");
            holder.tvStatus.setTextColor(Color.parseColor("#FF6B6B"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
        }

        // Load image
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            Glide.with(context)
                .load(product.getImageUrls().get(0))
                .placeholder(R.drawable.placeholder_image)
                .into(holder.ivProductImage);
        } else {
            holder.ivProductImage.setImageResource(R.drawable.placeholder_image);
        }

        // Click listeners
        holder.btnEdit.setOnClickListener(v -> listener.onEditProduct(product));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteProduct(product));
        holder.btnToggleVisibility.setOnClickListener(v -> listener.onToggleVisibility(product));
        holder.btnVariants.setOnClickListener(v -> listener.onManageVariants(product));
        holder.btnInventory.setOnClickListener(v -> listener.onManageInventory(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardProduct;
        ImageView ivProductImage;
        TextView tvProductName, tvProductCategory, tvProductPrice;
        TextView tvProductId, tvStock, tvStatus;
        Button btnEdit, btnDelete, btnToggleVisibility, btnVariants, btnInventory;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardProduct = itemView.findViewById(R.id.cardProduct);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategory = itemView.findViewById(R.id.tvProductCategory);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductId = itemView.findViewById(R.id.tvProductId);
            tvStock = itemView.findViewById(R.id.tvStock);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggleVisibility = itemView.findViewById(R.id.btnToggleVisibility);
            btnVariants = itemView.findViewById(R.id.btnVariants);
            btnInventory = itemView.findViewById(R.id.btnInventory);
        }
    }
}
