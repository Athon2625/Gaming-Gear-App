package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;

import java.util.List;

public class ProductImagePagerAdapter extends RecyclerView.Adapter<ProductImagePagerAdapter.ImageViewHolder> {
    private Context context;
    private List<String> images;

    public ProductImagePagerAdapter(Context context, List<String> images) {
        this.context = context;
        this.images = images;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_pager, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String url = images.get(position);
        android.util.Log.d("ProductImagePager", "Loading image " + position + ": " + url);
        
        // Handle empty/null URL
        if (url == null || url.trim().isEmpty()) {
            android.util.Log.w("ProductImagePager", "Empty URL, using placeholder");
            holder.imageView.setImageResource(R.drawable.ic_launcher_foreground);
            return;
        }
        
        // Check if it's a drawable resource name or URL
        if (url.startsWith("http://") || url.startsWith("https://")) {
            // Load from URL
            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(@androidx.annotation.Nullable com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            android.util.Log.e("ProductImagePager", "Failed to load image: " + url, e);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            android.util.Log.d("ProductImagePager", "✅ Image loaded successfully: " + url);
                            return false;
                        }
                    })
                    .into(holder.imageView);
        } else {
            // Load from drawable resource
            int drawableId = context.getResources().getIdentifier(
                url, "drawable", context.getPackageName()
            );
            if (drawableId != 0) {
                Glide.with(context)
                        .load(drawableId)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(holder.imageView);
            } else {
                android.util.Log.w("ProductImagePager", "Drawable not found: " + url);
                holder.imageView.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }
    }

    @Override
    public int getItemCount() {
        return images == null ? 0 : images.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.ivPagerImage);
        }
    }
}

