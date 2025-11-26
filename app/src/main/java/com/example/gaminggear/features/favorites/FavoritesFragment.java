package com.example.gaminggear.features.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.gaminggear.adapter.ProductAdapter;
import com.example.gaminggear.databinding.FragmentFavoritesBinding;
import com.example.gaminggear.features.product.ProductDetailActivity;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.utils.FavoritesManager;
import com.example.gaminggear.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private ProductViewModel productViewModel;
    private ProductAdapter productAdapter;
    private FavoritesManager favoritesManager;
    private List<Product> allProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        favoritesManager = FavoritesManager.getInstance(requireContext());
        
        setupViews();
        loadProducts();
    }

    private void setupViews() {
        productAdapter = new ProductAdapter(requireContext(), new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
                intent.putExtra(com.example.gaminggear.utils.Constants.EXTRA_PRODUCT_ID, product.getId());
                startActivity(intent);
            }

            @Override
            public void onAddToCartClick(Product product) {
                Toast.makeText(requireContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvFavorites.setAdapter(productAdapter);
        binding.rvFavorites.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        
        // Handle "Explore Products" button click
        binding.btnExploreFavorites.setOnClickListener(v -> {
            // Switch to Home tab
            if (getActivity() != null && getActivity() instanceof com.example.gaminggear.MainActivity) {
                ((com.example.gaminggear.MainActivity) getActivity()).navigateToHomeTab();
            }
        });
    }

    private void loadProducts() {
        // Chỉ observe MỘT LẦN khi fragment được tạo
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                allProducts = new ArrayList<>(products);
                updateFavoritesList();
            }
        });
    }

    private void updateFavoritesList() {
        Set<String> favIds = favoritesManager.getFavorites();
        
        android.util.Log.d("FavoritesFragment", "=== UPDATE FAVORITES LIST ===");
        android.util.Log.d("FavoritesFragment", "Favorites IDs count: " + (favIds != null ? favIds.size() : 0));
        android.util.Log.d("FavoritesFragment", "All products count: " + allProducts.size());
        
        if (favIds != null) {
            for (String id : favIds) {
                android.util.Log.d("FavoritesFragment", "Fav ID: " + id);
            }
        }
        
        if (favIds == null || favIds.isEmpty()) {
            binding.layoutEmptyFavorites.setVisibility(View.VISIBLE);
            binding.rvFavorites.setVisibility(View.GONE);
            binding.tvFavCount.setText("0 sản phẩm");
            productAdapter.setProducts(new ArrayList<>());
            android.util.Log.d("FavoritesFragment", "No favorites - showing empty state");
            return;
        }

        // Filter products dựa trên favorite IDs
        List<Product> favProducts = new ArrayList<>();
        for (Product p : allProducts) {
            if (favIds.contains(p.getId())) {
                favProducts.add(p);
                android.util.Log.d("FavoritesFragment", "✓ Matched favorite: " + p.getId() + " - " + p.getName());
            }
        }
        
        android.util.Log.d("FavoritesFragment", "Final matched products: " + favProducts.size());
        
        if (favProducts.isEmpty()) {
            binding.layoutEmptyFavorites.setVisibility(View.VISIBLE);
            binding.rvFavorites.setVisibility(View.GONE);
            binding.tvFavCount.setText("0 sản phẩm");
        } else {
            binding.layoutEmptyFavorites.setVisibility(View.GONE);
            binding.rvFavorites.setVisibility(View.VISIBLE);
            binding.tvFavCount.setText(favProducts.size() + " sản phẩm");
        }
        
        productAdapter.setProducts(favProducts);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh danh sách khi quay lại fragment
        updateFavoritesList();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
