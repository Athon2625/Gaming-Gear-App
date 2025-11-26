package com.example.gaminggear.features.home;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.gaminggear.adapter.BannerAdapter;
import com.example.gaminggear.adapter.CategoryAdapter;
import com.example.gaminggear.adapter.ProductAdapter;
import com.example.gaminggear.R;
import com.example.gaminggear.data.MockDataSource;
import com.example.gaminggear.databinding.FragmentHomeBinding;
import com.example.gaminggear.features.product.ProductDetailActivity;
import com.example.gaminggear.model.Banner;
import com.example.gaminggear.model.Category;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ProductViewModel productViewModel;
    private ProductAdapter productAdapter;
    private ProductAdapter flashSaleAdapter;
    private CategoryAdapter categoryAdapter;
    private BannerAdapter bannerAdapter;
    private Handler bannerHandler;
    private Runnable bannerRunnable;
    private CountDownTimer flashSaleTimer;
    private String selectedCategory = "All";
    private List<Product> allProducts = new ArrayList<>();
    
    // Banner auto-scroll constants
    private static final long BANNER_AUTO_SCROLL_DELAY = 3000; // 3 seconds
    private static final long FLASH_SALE_DURATION = 2 * 60 * 60 * 1000; // 2 hours in milliseconds

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.util.Log.d("HomeFragment", "onCreateView started");
        try {
            binding = FragmentHomeBinding.inflate(inflater, container, false);
            android.util.Log.d("HomeFragment", "Binding inflated successfully");
            return binding.getRoot();
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error in onCreateView: " + e.getMessage(), e);
            // Return a simple view if binding fails
            android.widget.TextView tv = new android.widget.TextView(requireContext());
            tv.setText("Error loading home screen");
            tv.setGravity(android.view.Gravity.CENTER);
            return tv;
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        android.util.Log.d("HomeFragment", "onViewCreated started");
        
        try {
            productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
            android.util.Log.d("HomeFragment", "ViewModel created");
            
            setupProducts();
            android.util.Log.d("HomeFragment", "Products setup done");
            
            setupFlashSale();
            android.util.Log.d("HomeFragment", "Flash sale setup done");
            
            setupCategories();
            android.util.Log.d("HomeFragment", "Categories setup done");
            
            setupBanner();
            android.util.Log.d("HomeFragment", "Banner setup done");
            
            setupFlashSaleTimer();
            android.util.Log.d("HomeFragment", "Flash sale timer setup done");
            
            setupSearchListener();
            android.util.Log.d("HomeFragment", "Search listener setup done");
            
            setupFilterButton();
            android.util.Log.d("HomeFragment", "Filter button setup done");
            
            setupCartButton();
            android.util.Log.d("HomeFragment", "Cart button setup done");
            
            // Observe filtered products
            productViewModel.getFilteredProducts().observe(getViewLifecycleOwner(), filtered -> {
                if (filtered != null && productAdapter != null) {
                    productAdapter.setProducts(filtered);
                }
            });

            loadProducts();
            android.util.Log.d("HomeFragment", "Load products called");
        } catch (Exception e) {
            e.printStackTrace();
            android.util.Log.e("HomeFragment", "Error in onViewCreated: " + e.getMessage(), e);
            // Show error but don't crash
            try {
                android.widget.Toast.makeText(requireContext(), 
                    "Error: " + e.getMessage(), 
                    android.widget.Toast.LENGTH_LONG).show();
            } catch (Exception ignored) {}
        }
    }

    private void setupBanner() {
        try {
            if (binding == null || binding.viewPagerBanner == null) {
                android.util.Log.e("HomeFragment", "Binding or viewPagerBanner is null");
                return;
            }
            
            // Initialize banner adapter
            bannerAdapter = new BannerAdapter(requireContext(), banner -> {
                // Handle banner click - could navigate to product/category
                android.util.Log.d("HomeFragment", "Banner clicked: " + banner.getId());
                Toast.makeText(requireContext(), "Banner: " + banner.getTitle(), Toast.LENGTH_SHORT).show();
            });
            
            binding.viewPagerBanner.setAdapter(bannerAdapter);
            
            // Create sample banners (in production, load from Firebase)
            List<Banner> banners = new ArrayList<>();
            banners.add(new Banner("1", "banner_gaming_1", "Flash Sale", ""));
            banners.add(new Banner("2", "banner_gaming_2", "New Arrivals", ""));
            banners.add(new Banner("3", "banner_gaming_3", "Best Sellers", ""));
            
            bannerAdapter.setBanners(banners);
            
            // Setup auto-scroll
            bannerHandler = new Handler(Looper.getMainLooper());
            bannerRunnable = new Runnable() {
                @Override
                public void run() {
                    if (binding != null && binding.viewPagerBanner != null) {
                        int currentItem = binding.viewPagerBanner.getCurrentItem();
                        int nextItem = (currentItem + 1) % banners.size();
                        binding.viewPagerBanner.setCurrentItem(nextItem, true);
                        bannerHandler.postDelayed(this, BANNER_AUTO_SCROLL_DELAY);
                    }
                }
            };
            bannerHandler.postDelayed(bannerRunnable, BANNER_AUTO_SCROLL_DELAY);
            
            // Dots indicator update
            binding.viewPagerBanner.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    updateBannerIndicators(position);
                }
            });
            
            // Initialize dots
            updateBannerIndicators(0);
            
            android.util.Log.d("HomeFragment", "Banner setup completed with " + banners.size() + " banners");
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up banner: " + e.getMessage(), e);
        }
    }

    private void setupCategories() {
        try {
            if (binding == null || binding.rvCategories == null) {
                android.util.Log.e("HomeFragment", "Binding or rvCategories is null");
                return;
            }
            
            categoryAdapter = new CategoryAdapter(requireContext(), (category, position) -> {
                try {
                    selectedCategory = category.getId();
                    android.util.Log.d("HomeFragment", "🎯 Category clicked: " + category.getName() + " (ID: " + selectedCategory + ")");
                    categoryAdapter.setSelectedPosition(position);
                    
                    if (productAdapter == null) {
                        android.util.Log.e("HomeFragment", "❌ ProductAdapter is null!");
                        return;
                    }
                    
                    // Load products by category
                    loadProductsByCategory(selectedCategory);
                    
                    // Scroll to top
                    if (binding.rvProducts != null) {
                        binding.rvProducts.smoothScrollToPosition(0);
                    }
                } catch (Exception e) {
                    android.util.Log.e("HomeFragment", "❌ Error in category click: " + e.getMessage(), e);
                }
            });
            
            binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
            binding.rvCategories.setAdapter(categoryAdapter);
            
            List<Category> categories = new ArrayList<>();
            categories.add(new Category("All", "All", Constants.CATEGORY_IMG_ALL));
            categories.add(new Category(Constants.CATEGORY_MOUSE, "Mouse", Constants.CATEGORY_IMG_MOUSE));
            categories.add(new Category(Constants.CATEGORY_KEYBOARD, "Keyboard", Constants.CATEGORY_IMG_KEYBOARD));
            categories.add(new Category(Constants.CATEGORY_HEADSET, "Headset", Constants.CATEGORY_IMG_HEADSET));
            categories.add(new Category(Constants.CATEGORY_SCREEN, "Screen", Constants.CATEGORY_IMG_SCREEN));
            categories.add(new Category(Constants.CATEGORY_CONTROLLER, "Controller", Constants.CATEGORY_IMG_CONTROLLER));
            categories.add(new Category(Constants.CATEGORY_CHAIR, "Chair", Constants.CATEGORY_IMG_CHAIR));
            categories.add(new Category(Constants.CATEGORY_MOUSEPAD, "Mousepad", Constants.CATEGORY_IMG_MOUSEPAD));
            categories.add(new Category(Constants.CATEGORY_WEBCAM, "Webcam", Constants.CATEGORY_IMG_WEBCAM));
            categories.add(new Category(Constants.CATEGORY_SPEAKER, "Speaker", Constants.CATEGORY_IMG_SPEAKER));
            
            categoryAdapter.setCategories(categories);
            categoryAdapter.setSelectedPosition(0);
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up categories: " + e.getMessage(), e);
        }
    }

    private void setupProducts() {
        try {
            if (binding == null || binding.rvProducts == null) {
                android.util.Log.e("HomeFragment", "Binding or rvProducts is null");
                return;
            }
            
            productAdapter = new ProductAdapter(requireContext(), new ProductAdapter.OnProductClickListener() {
                @Override
                public void onProductClick(Product product) {
                    android.util.Log.d("HomeFragment", "onProductClick called for: " + product.getName());
                    try {
                        Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
                        intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
                        android.util.Log.d("HomeFragment", "Starting ProductDetailActivity with ID: " + product.getId());
                        startActivity(intent);
                    } catch (Exception e) {
                        android.util.Log.e("HomeFragment", "Error opening product detail: " + e.getMessage(), e);
                        android.widget.Toast.makeText(requireContext(), "Lỗi: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onAddToCartClick(Product product) {
                    android.util.Log.d("HomeFragment", "Add to cart: " + product.getName());
                    Toast.makeText(requireContext(), "Đã thêm " + product.getName() + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
                    // TODO: Implement add to cart functionality
                }
            });
            
            // Setup GridLayoutManager with proper spacing
            androidx.recyclerview.widget.GridLayoutManager gridLayoutManager = 
                new androidx.recyclerview.widget.GridLayoutManager(requireContext(), 2);
            binding.rvProducts.setLayoutManager(gridLayoutManager);
            binding.rvProducts.setAdapter(productAdapter);
            
            // Add item decoration for better spacing
            int spacing = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
            binding.rvProducts.addItemDecoration(new androidx.recyclerview.widget.RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@androidx.annotation.NonNull android.graphics.Rect outRect, 
                                          @androidx.annotation.NonNull android.view.View view,
                                          @androidx.annotation.NonNull androidx.recyclerview.widget.RecyclerView parent,
                                          @androidx.annotation.NonNull androidx.recyclerview.widget.RecyclerView.State state) {
                    outRect.left = spacing;
                    outRect.right = spacing;
                    outRect.top = spacing;
                    outRect.bottom = spacing;
                }
            });
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up products: " + e.getMessage(), e);
        }
    }

    private android.os.Handler searchHandler = new android.os.Handler();
    private Runnable searchRunnable;
    
    private void setupSearchListener() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Remove previous search callback
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                
                // Create new search callback with 300ms delay (debounce)
                searchRunnable = () -> {
                    String query = s.toString().trim();
                    if (query.isEmpty()) {
                        // Show all products when search is empty
                        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), results -> {
                            if (results != null) {
                                productAdapter.setProducts(results);
                            }
                        });
                    } else {
                        // Search with query
                        productViewModel.searchProducts(query).observe(getViewLifecycleOwner(), results -> {
                            if (results != null) {
                                productAdapter.setProducts(results);
                                // Show message if no results
                                if (results.isEmpty()) {
                                    Toast.makeText(requireContext(), 
                                        "Không tìm thấy sản phẩm nào cho: " + query, 
                                        Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                };
                
                // Post delayed to avoid searching on every keystroke
                searchHandler.postDelayed(searchRunnable, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilterButton() {
        binding.btnFilter.setOnClickListener(v -> {
            // Prepare dynamic brand and category lists
            List<String> brands = new ArrayList<>();
            List<String> categories = new ArrayList<>();
            try {
                List<Product> products = allProducts;
                for (Product p : products) {
                    if (p.getBrand() != null && !brands.contains(p.getBrand())) brands.add(p.getBrand());
                    if (p.getCategory() != null && !categories.contains(p.getCategory())) categories.add(p.getCategory());
                }
            } catch (Exception ignored) {}

            ProductFilterBottomSheet.FilterListener listener = new ProductFilterBottomSheet.FilterListener() {
                @Override
                public void onApplyFilter(String category, String brand, double minPrice, double maxPrice, double minRating, boolean inStockOnly, String sort) {
                    String catToUse = category == null || category.equals("All Categories") || category.equals("All") ? selectedCategory : category;
                    String brandToUse = brand == null || brand.equals("All Brands") || brand.equals("All") ? null : brand;
                    productViewModel.filterProducts(allProducts, catToUse, brandToUse, minPrice, maxPrice, minRating, inStockOnly, sort);
                }

                @Override
                public void onReset() {
                    productAdapter.setProducts(allProducts);
                }
            };
            ProductFilterBottomSheet sheet = new ProductFilterBottomSheet(listener, brands, categories);
            sheet.show(getChildFragmentManager(), "filter_sheet");
        });

        // Long press filter -> show guest cart json (debug)
        binding.btnFilter.setOnLongClickListener(v -> {
            com.example.gaminggear.repository.CartRepository repo = new com.example.gaminggear.repository.CartRepository();
            String json = repo.getRawCartJson(com.example.gaminggear.utils.Constants.GUEST_USER_ID);
            android.widget.Toast.makeText(requireContext(), json, android.widget.Toast.LENGTH_LONG).show();
            return true;
        });
    }

    private void loadProducts() {
        try {
            productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
                try {
                    if (products != null && products.size() > 0) {
                        android.util.Log.d("HomeFragment", "📦 Loaded " + products.size() + " products from Firebase");
                        allProducts = new ArrayList<>(products);
                        
                        if (productAdapter != null) {
                            productAdapter.setProducts(products);
                            android.util.Log.d("HomeFragment", "✅ ProductAdapter updated with " + products.size() + " products");
                        } else {
                            android.util.Log.e("HomeFragment", "❌ ProductAdapter is null when loading products");
                        }
                    } else {
                        android.util.Log.w("HomeFragment", "⚠️ No products loaded (null or empty)");
                        android.widget.Toast.makeText(requireContext(), 
                            "No products available", 
                            android.widget.Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    android.util.Log.e("HomeFragment", "Error in products observer: " + e.getMessage(), e);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            android.util.Log.e("HomeFragment", "Error loading products: " + e.getMessage(), e);
            android.widget.Toast.makeText(requireContext(), 
                "Error loading products: " + e.getMessage(), 
                android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProductsByCategory(String category) {
        try {
            if (category == null || category.equals("All")) {
                // Load all products
                android.util.Log.d("HomeFragment", "📥 Loading all products from Firebase...");
                productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
                    if (products != null) {
                        android.util.Log.d("HomeFragment", "✅ Loaded " + products.size() + " products");
                        allProducts = new ArrayList<>(products);
                        if (productAdapter != null) {
                            productAdapter.setProducts(products);
                        }
                    }
                });
            } else {
                // Load products by category
                android.util.Log.d("HomeFragment", "📥 Querying Firebase for category: " + category);
                productViewModel.getProductsByCategory(category).observe(getViewLifecycleOwner(), products -> {
                    if (products != null) {
                        android.util.Log.d("HomeFragment", "✅ Found " + products.size() + " products in category: " + category);
                        if (productAdapter != null) {
                            productAdapter.setProducts(products);
                        }
                        
                        // Show message if empty
                        if (products.isEmpty()) {
                            android.widget.Toast.makeText(requireContext(), 
                                "Không có sản phẩm trong danh mục này", 
                                android.widget.Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        android.util.Log.e("HomeFragment", "❌ Products is null for category: " + category);
                    }
                });
            }
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error loading products by category: " + e.getMessage(), e);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (bannerHandler != null && bannerRunnable != null) {
            bannerHandler.removeCallbacks(bannerRunnable);
        }
        if (flashSaleTimer != null) {
            flashSaleTimer.cancel();
        }
        binding = null;
    }
    
    private void setupFlashSale() {
        try {
            if (binding == null || binding.rvFlashSale == null) {
                android.util.Log.e("HomeFragment", "Binding or rvFlashSale is null");
                return;
            }
            
            flashSaleAdapter = new ProductAdapter(requireContext(), new ProductAdapter.OnProductClickListener() {
                @Override
                public void onProductClick(Product product) {
                    Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
                    intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
                    startActivity(intent);
                }

                @Override
                public void onAddToCartClick(Product product) {
                    Toast.makeText(requireContext(), "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                }
            });
            
            binding.rvFlashSale.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
            binding.rvFlashSale.setAdapter(flashSaleAdapter);
            
            // Load flash sale products (products with isFlashSale = true)
            // In production, query from Firebase with .whereEqualTo("isFlashSale", true)
            android.util.Log.d("HomeFragment", "Flash sale RecyclerView setup completed");
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up flash sale: " + e.getMessage(), e);
        }
    }
    
    private void setupFlashSaleTimer() {
        try {
            if (binding == null || binding.tvCountdown == null) {
                android.util.Log.e("HomeFragment", "Binding or tvCountdown is null");
                return;
            }
            
            // 2-hour countdown timer
            flashSaleTimer = new CountDownTimer(FLASH_SALE_DURATION, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished);
                    long minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60;
                    long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60;
                    
                    String timeString = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds);
                    if (binding != null && binding.tvCountdown != null) {
                        binding.tvCountdown.setText(timeString);
                    }
                }

                @Override
                public void onFinish() {
                    if (binding != null && binding.tvCountdown != null) {
                        binding.tvCountdown.setText("00:00:00");
                    }
                    Toast.makeText(requireContext(), "Flash Sale đã kết thúc!", Toast.LENGTH_SHORT).show();
                }
            };
            flashSaleTimer.start();
            
            android.util.Log.d("HomeFragment", "Flash sale timer started");
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up flash sale timer: " + e.getMessage(), e);
        }
    }
    
    private void setupCartButton() {
        try {
            if (binding == null || binding.ivCart == null) {
                android.util.Log.e("HomeFragment", "Binding or ivCart is null");
                return;
            }
            
            binding.ivCart.setOnClickListener(v -> {
                Toast.makeText(requireContext(), "Giỏ hàng", Toast.LENGTH_SHORT).show();
                // TODO: Navigate to cart screen
            });
            
            // Update cart badge (in production, observe cart items count)
            if (binding.tvCartBadge != null) {
                binding.tvCartBadge.setVisibility(View.VISIBLE);
                binding.tvCartBadge.setText("3"); // Sample count
            }
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error setting up cart button: " + e.getMessage(), e);
        }
    }

    private void setupBannerIndicators(int count) {
        // Indicators setup would go here if needed
        // For now, using LinearLayout with dots in XML
    }

    private void updateBannerIndicators(int position) {
        // Update active dot indicator
        // In production, iterate through linearLayoutIndicators children and set alpha
        android.util.Log.d("HomeFragment", "Banner indicator updated to position: " + position);
    }
}
