package com.example.gaminggear.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.databinding.ItemProductBinding;
import com.example.gaminggear.model.Product;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private List<Product> productListFull;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onAddToCartClick(Product product);
    }

    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.context = context;
        this.productList = new ArrayList<>();
        this.productListFull = new ArrayList<>();
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        android.util.Log.d("ProductAdapter", "📦 setProducts called with " + (products != null ? products.size() : "NULL") + " products");
        this.productList = products;
        this.productListFull = new ArrayList<>(products);
        android.util.Log.d("ProductAdapter", "✅ productList size: " + this.productList.size() + ", productListFull size: " + this.productListFull.size());
        notifyDataSetChanged();
    }

    public void updateProducts(List<Product> products) {
        android.util.Log.d("ProductAdapter", "🔄 updateProducts called with " + (products != null ? products.size() : "NULL") + " products");
        this.productList = products;
        android.util.Log.d("ProductAdapter", "✅ productList updated to size: " + this.productList.size());
        notifyDataSetChanged();
    }

    public void filterByCategory(String category) {
        if (category == null || category.isEmpty() || category.equals("All")) {
            productList = new ArrayList<>(productListFull);
        } else {
            productList = new ArrayList<>();
            for (Product product : productListFull) {
                if (product.getCategory().equalsIgnoreCase(category)) {
                    productList.add(product);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void search(String query) {
        if (query == null || query.isEmpty()) {
            productList = new ArrayList<>(productListFull);
        } else {
            productList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase();
            for (Product product : productListFull) {
                if (product.getName().toLowerCase().contains(lowerCaseQuery) ||
                    product.getDescription().toLowerCase().contains(lowerCaseQuery) ||
                    product.getBrand().toLowerCase().contains(lowerCaseQuery)) {
                    productList.add(product);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
            LayoutInflater.from(context), parent, false
        );
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;
        private final NumberFormat priceFormatter;

        public ProductViewHolder(@NonNull ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.priceFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            
            // Strikethrough for old price
            binding.tvOriginalPrice.setPaintFlags(
                binding.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
            
            // Click listeners
            binding.cardProduct.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Product product = productList.get(position);
                    android.util.Log.d("ProductAdapter", "🎯 Product clicked: " + product.getName());
                    listener.onProductClick(product);
                }
            });
            
            binding.btnBuyNow.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Product product = productList.get(position);
                    android.util.Log.d("ProductAdapter", "🛒 Add to cart: " + product.getName());
                    listener.onAddToCartClick(product);
                }
            });
        }

        public void bind(Product product) {
            android.util.Log.d("ProductAdapter", "⚙️ Binding product: " + product.getName());
            
            // Product name
            binding.tvProductName.setText(product.getName());
            
            // Handle discount pricing
            if (product.hasDiscount()) {
                // Show old price with strikethrough
                binding.tvOriginalPrice.setVisibility(View.VISIBLE);
                binding.tvOriginalPrice.setText(priceFormatter.format(product.getOldPrice()) + "đ");
                
                // Show discounted price
                binding.tvProductPrice.setText(priceFormatter.format(product.getPrice()) + "đ");
                
                // Show discount badge
                binding.tvDiscount.setVisibility(View.VISIBLE);
                binding.tvDiscount.setText("-" + product.getDiscountPercent() + "%");
            } else {
                // No discount - hide old price and badge
                binding.tvOriginalPrice.setVisibility(View.GONE);
                binding.tvDiscount.setVisibility(View.GONE);
                binding.tvProductPrice.setText(priceFormatter.format(product.getPrice()) + "đ");
            }

            // Load product image
            String imageUrl = product.getMainImageUrl();
            if (imageUrl == null || imageUrl.isEmpty()) {
                if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
                    imageUrl = product.getImageUrls().get(0);
                }
            }
            
            if (imageUrl != null && !imageUrl.isEmpty()) {
                if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                    // Load from URL
                    Glide.with(context)
                        .load(imageUrl)
                        .placeholder(R.color.gray_light)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(binding.ivProductImage);
                } else {
                    // Load from drawable resource
                    int drawableId = context.getResources().getIdentifier(
                        imageUrl, "drawable", context.getPackageName()
                    );
                    if (drawableId != 0) {
                        Glide.with(context)
                            .load(drawableId)
                            .placeholder(R.color.gray_light)
                            .error(R.drawable.ic_launcher_foreground)
                            .centerCrop()
                            .into(binding.ivProductImage);
                    } else {
                        binding.ivProductImage.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                }
            } else {
                binding.ivProductImage.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }
    }
}
