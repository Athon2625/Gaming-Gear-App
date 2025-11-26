package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.model.Product;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RelatedProductsAdapter extends RecyclerView.Adapter<RelatedProductsAdapter.ProductViewHolder> {
    private Context context;
    private List<Product> products;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    public RelatedProductsAdapter(Context context, List<Product> products, OnItemClickListener listener) {
        this.context = context;
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_related_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.bind(p);
    }

    @Override
    public int getItemCount() {
        return products == null ? 0 : products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivRelatedImage);
            tvName = itemView.findViewById(R.id.tvRelatedName);
            tvPrice = itemView.findViewById(R.id.tvRelatedPrice);
        }

        public void bind(Product p) {
            tvName.setText(p.getName());
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));
            tvPrice.setText(nf.format(p.getPrice()));
            
            // Load image - try mainImageUrl first, then imageUrls list
            String imageUrl = p.getMainImageUrl();
            if (imageUrl == null || imageUrl.isEmpty()) {
                if (p.getImageUrls() != null && !p.getImageUrls().isEmpty()) {
                    imageUrl = p.getImageUrls().get(0);
                }
            }
            
            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(ivProduct);
            } else {
                ivProduct.setImageResource(R.drawable.ic_launcher_foreground);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(p);
            });
        }
    }
}

