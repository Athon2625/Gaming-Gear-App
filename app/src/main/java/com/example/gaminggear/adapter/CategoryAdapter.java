package com.example.gaminggear.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.databinding.ItemCategoryBinding;
import com.example.gaminggear.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private Context context;
    private List<Category> categoryList;
    private OnCategoryClickListener listener;
    private int selectedPosition = -1;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category, int position);
    }

    public CategoryAdapter(Context context, OnCategoryClickListener listener) {
        this.context = context;
        this.categoryList = new ArrayList<>();
        this.listener = listener;
    }

    public void setCategories(List<Category> categories) {
        this.categoryList = categories;
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;
        if (previousPosition != -1) {
            notifyItemChanged(previousPosition);
        }
        notifyItemChanged(selectedPosition);
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(context), parent, false
        );
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);
        holder.bind(category, position);
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        public CategoryViewHolder(@NonNull ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            binding.cardCategory.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Category category = categoryList.get(position);
                    listener.onCategoryClick(category, position);
                }
            });
        }

        public void bind(Category category, int position) {
            binding.tvCategoryName.setText(category.getName());

            // Load category image with Glide
            if (category.getIconUrl() != null && !category.getIconUrl().isEmpty()) {
                if (category.getIconUrl().startsWith("http://") || category.getIconUrl().startsWith("https://")) {
                    Glide.with(context)
                        .load(category.getIconUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .centerCrop()
                        .into(binding.ivCategoryIcon);
                } else {
                    // Load from drawable resource
                    int drawableId = context.getResources().getIdentifier(
                        category.getIconUrl(), "drawable", context.getPackageName()
                    );
                    if (drawableId != 0) {
                        binding.ivCategoryIcon.setImageResource(drawableId);
                    } else {
                        binding.ivCategoryIcon.setImageResource(R.drawable.ic_launcher_foreground);
                    }
                }
            } else {
                binding.ivCategoryIcon.setImageResource(R.drawable.ic_launcher_foreground);
            }

            // GearVN Style: Selected category has red background, others white with gray border
            if (position == selectedPosition) {
                // Selected state - Red GearVN theme
                binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorPrimary));
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            } else {
                // Normal state - White background with gray border
                binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
            }
        }
    }
}
