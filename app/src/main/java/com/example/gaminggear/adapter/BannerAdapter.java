package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.databinding.ItemBannerBinding;
import com.example.gaminggear.model.Banner;

import java.util.ArrayList;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private Context context;
    private List<Banner> bannerList;
    private OnBannerClickListener listener;

    public interface OnBannerClickListener {
        void onBannerClick(Banner banner);
    }

    public BannerAdapter(Context context, OnBannerClickListener listener) {
        this.context = context;
        this.bannerList = new ArrayList<>();
        this.listener = listener;
    }

    public void setBanners(List<Banner> banners) {
        this.bannerList = banners != null ? banners : new ArrayList<>();
        android.util.Log.d("BannerAdapter", "setBanners: " + (banners != null ? banners.size() : "NULL") + " banners");
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBannerBinding binding = ItemBannerBinding.inflate(
            LayoutInflater.from(context), parent, false
        );
        return new BannerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        Banner banner = bannerList.get(position);
        holder.bind(banner);
    }

    @Override
    public int getItemCount() {
        return bannerList.size();
    }

    class BannerViewHolder extends RecyclerView.ViewHolder {
        private final ItemBannerBinding binding;

        public BannerViewHolder(@NonNull ItemBannerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            binding.ivBanner.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Banner banner = bannerList.get(position);
                    android.util.Log.d("BannerAdapter", "Banner clicked: " + banner.getId());
                    listener.onBannerClick(banner);
                }
            });
        }

        public void bind(Banner banner) {
            try {
                android.util.Log.d("BannerAdapter", "Loading banner: " + banner.getImageUrl());
                
                String imageUrl = banner.getImageUrl();
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                        // Load from URL
                        Glide.with(context)
                            .load(imageUrl)
                            .placeholder(R.color.gray_light)
                            .error(R.drawable.ic_launcher_background)
                            .centerCrop()
                            .into(binding.ivBanner);
                    } else {
                        // Load from drawable resource
                        int drawableId = context.getResources().getIdentifier(
                            imageUrl, "drawable", context.getPackageName()
                        );
                        if (drawableId != 0) {
                            Glide.with(context)
                                .load(drawableId)
                                .placeholder(R.color.gray_light)
                                .error(R.drawable.ic_launcher_background)
                                .centerCrop()
                                .into(binding.ivBanner);
                        } else {
                            binding.ivBanner.setImageResource(R.drawable.ic_launcher_background);
                        }
                    }
                } else {
                    binding.ivBanner.setImageResource(R.drawable.ic_launcher_background);
                }
            } catch (Exception e) {
                android.util.Log.e("BannerAdapter", "Error loading banner: " + e.getMessage(), e);
                binding.ivBanner.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }
}
