package com.example.gaminggear.features.product;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.MainActivity;
import com.example.gaminggear.R;
import com.example.gaminggear.adapter.ProductImagePagerAdapter;
import com.example.gaminggear.adapter.RelatedProductsAdapter;
import com.example.gaminggear.adapter.ReviewAdapter;
import com.example.gaminggear.databinding.ActivityProductDetailGearvnBinding;
import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.FavoritesManager;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.CartViewModel;
import com.example.gaminggear.viewmodel.ProductViewModel;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * ProductDetailActivityGearVN - GearVN Style 100% Implementation
 * Hiển thị chi tiết sản phẩm theo đúng style GearVN với:
 * - Image Slider (ViewPager2 + Dots)
 * - Price Block (Giá cũ gạch ngang + Giá mới màu đỏ + Chip tiết kiệm)
 * - Promo Box (Viền nét đứt đỏ + Danh sách quà tặng)
 * - Tech Specs (TableLayout màu xen kẽ)
 * - Sticky Bottom Bar (Thêm vào giỏ + Mua ngay)
 * - Wishlist Logic (Toggle trạng thái tim)
 */
public class ProductDetailActivityGearVN extends AppCompatActivity {

    private ActivityProductDetailGearvnBinding binding;
    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private ReviewAdapter reviewAdapter;
    private RelatedProductsAdapter relatedAdapter;
    private ProductImagePagerAdapter imagePagerAdapter;
    private String productId;
    private Product currentProduct;
    private FavoritesManager favoritesManager;
    private NumberFormat priceFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailGearvnBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        android.util.Log.d("ProductDetail", "📦 onCreate - Product ID: " + productId);

        if (productId == null || productId.trim().isEmpty()) {
            android.util.Log.e("ProductDetail", "❌ Product ID is NULL!");
            Toast.makeText(this, "Lỗi: Không có ID sản phẩm", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        favoritesManager = FavoritesManager.getInstance(this);
        priceFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));

        setupToolbar();
        setupImageSlider();
        setupButtons();
        loadProductDetail();
    }

    // ==================== SETUP METHODS ====================

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupImageSlider() {
        imagePagerAdapter = new ProductImagePagerAdapter(this, new ArrayList<>());
        binding.viewPagerImages.setAdapter(imagePagerAdapter);
    }

    private void setupButtons() {
        // Nút "Thêm vào giỏ"
        binding.btnAddToCart.setOnClickListener(v -> addToCart(false));

        // Nút "MUA NGAY"
        binding.btnBuyNow.setOnClickListener(v -> addToCart(true));

        // Nút Wishlist (Tim)
        binding.ivWishlist.setOnClickListener(v -> toggleWishlist());

        // Nút "Xem thêm/Thu gọn" description
        binding.btnExpandDescription.setOnClickListener(v -> {
            if (binding.tvProductDescription.getMaxLines() == Integer.MAX_VALUE) {
                binding.tvProductDescription.setMaxLines(3);
                binding.btnExpandDescription.setText("Xem thêm ▼");
            } else {
                binding.tvProductDescription.setMaxLines(Integer.MAX_VALUE);
                binding.btnExpandDescription.setText("Thu gọn ▲");
            }
        });
    }

    // ==================== LOAD DATA ====================

    private void loadProductDetail() {
        android.util.Log.d("ProductDetail", "🔍 Loading product: " + productId);

        productViewModel.getProductById(productId).observe(this, product -> {
            if (product != null) {
                android.util.Log.d("ProductDetail", "✅ Product loaded: " + product.getName());
                currentProduct = product;
                runOnUiThread(() -> {
                    displayProduct(product);
                    loadReviews();
                    if (product.getCategory() != null) {
                        loadRelatedProducts(product.getCategory());
                    }
                });
            } else {
                android.util.Log.e("ProductDetail", "❌ Product is NULL for ID: " + productId);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    // ==================== DISPLAY METHODS ====================

    private void displayProduct(Product product) {
        try {
            // 1. Tên sản phẩm
            binding.tvProductName.setText(product.getName());

            // 2. Rating
            binding.ratingBar.setRating((float) product.getRating());
            binding.tvRatingCount.setText(String.format(Locale.US, "(%d đánh giá)", product.getReviewCount()));

            // 3. Price Block (GearVN Style)
            displayPriceBlock(product);

            // 4. Promo Box (Quà tặng)
            displayGifts(product.getGifts());

            // 5. Tech Specs (Table xen kẽ màu)
            displaySpecs(product.getSpecs());

            // 6. Description
            String description = product.getDescription() != null && !product.getDescription().isEmpty()
                    ? product.getDescription()
                    : "Chưa có mô tả sản phẩm.";
            binding.tvProductDescription.setText(description);
            binding.tvProductDescription.setMaxLines(3);

            // 7. Image Slider
            displayImages(product);

            // 8. Wishlist state
            updateWishlistIcon();

            // 9. Stock validation
            validateStock(product);

            Toast.makeText(this, "Đã tải: " + product.getName(), Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            android.util.Log.e("ProductDetail", "❌ Error displaying product: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi hiển thị sản phẩm", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Display Price Block theo GearVN Style:
     * - Giá niêm yết (gạch ngang, màu xám) nếu có discount
     * - Giá mới (màu đỏ #D71822, 24sp, Đậm)
     * - Chip "Tiết kiệm: xx%" nếu có discount
     */
    private void displayPriceBlock(Product product) {
        if (product.hasDiscount()) {
            // Hiển thị giá cũ với strikethrough
            binding.tvOldPrice.setVisibility(View.VISIBLE);
            binding.tvOldPrice.setText(priceFormatter.format(product.getOldPrice()) + "đ");
            binding.tvOldPrice.setPaintFlags(binding.tvOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            // Giá mới (sau discount)
            binding.tvNewPrice.setText(priceFormatter.format(product.getPrice()) + "đ");

            // Chip tiết kiệm
            binding.chipDiscount.setVisibility(View.VISIBLE);
            binding.chipDiscount.setText(String.format(Locale.US, "Tiết kiệm: %d%%", product.getDiscountPercent()));
        } else {
            // Không có discount - chỉ hiển thị giá bình thường
            binding.tvOldPrice.setVisibility(View.GONE);
            binding.chipDiscount.setVisibility(View.GONE);
            binding.tvNewPrice.setText(priceFormatter.format(product.getPrice()) + "đ");
        }
    }

    /**
     * Display Gifts (Quà tặng) với viền nét đứt đỏ
     */
    private void displayGifts(List<String> gifts) {
        if (gifts == null || gifts.isEmpty()) {
            binding.promoBox.setVisibility(View.GONE);
            return;
        }

        binding.promoBox.setVisibility(View.VISIBLE);
        binding.llGiftsList.removeAllViews();

        for (String gift : gifts) {
            TextView tvGift = new TextView(this);
            tvGift.setText("✓ " + gift);
            tvGift.setTextSize(14);
            tvGift.setTextColor(getResources().getColor(R.color.text_primary));
            tvGift.setPadding(0, 8, 0, 8);
            binding.llGiftsList.addView(tvGift);
        }
    }

    /**
     * Display Tech Specs trong TableLayout với màu xen kẽ
     * Dòng chẵn: Trắng, Dòng lẻ: Xám nhạt #F9F9F9
     */
    private void displaySpecs(Map<String, String> specs) {
        binding.tableSpecs.removeAllViews();

        if (specs == null || specs.isEmpty()) {
            // Fallback to techSpecs list if specs map is null
            if (currentProduct.getTechSpecs() != null && !currentProduct.getTechSpecs().isEmpty()) {
                displaySpecsFromList(currentProduct.getTechSpecs());
            } else {
                TextView tvNoSpecs = new TextView(this);
                tvNoSpecs.setText("Không có thông số kỹ thuật.");
                tvNoSpecs.setTextColor(getResources().getColor(R.color.text_secondary));
                tvNoSpecs.setPadding(16, 16, 16, 16);
                binding.tableSpecs.addView(tvNoSpecs);
            }
            return;
        }

        // Render specs từ Map
        int index = 0;
        for (Map.Entry<String, String> entry : specs.entrySet()) {
            TableRow row = new TableRow(this);

            // Background màu xen kẽ (Dòng chẵn: Trắng, Dòng lẻ: Xám)
            if (index % 2 == 0) {
                row.setBackgroundColor(Color.WHITE);
            } else {
                row.setBackgroundColor(Color.parseColor("#F9F9F9"));
            }

            // Column 1: Key (Tên thông số)
            TextView tvKey = new TextView(this);
            tvKey.setText(entry.getKey());
            tvKey.setTextSize(14);
            tvKey.setTextColor(getResources().getColor(R.color.text_secondary));
            tvKey.setPadding(16, 12, 16, 12);
            tvKey.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tvKey);

            // Column 2: Value (Giá trị)
            TextView tvValue = new TextView(this);
            tvValue.setText(entry.getValue());
            tvValue.setTextSize(14);
            tvValue.setTextColor(getResources().getColor(R.color.text_primary));
            tvValue.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);
            tvValue.setPadding(16, 12, 16, 12);
            tvValue.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tvValue);

            binding.tableSpecs.addView(row);
            index++;
        }
    }

    /**
     * Fallback: Display specs from List<String> if Map is null
     */
    private void displaySpecsFromList(List<String> specs) {
        binding.tableSpecs.removeAllViews();

        int index = 0;
        for (String spec : specs) {
            TableRow row = new TableRow(this);

            // Background màu xen kẽ
            if (index % 2 == 0) {
                row.setBackgroundColor(Color.WHITE);
            } else {
                row.setBackgroundColor(Color.parseColor("#F9F9F9"));
            }

            TextView tvSpec = new TextView(this);
            tvSpec.setText("• " + spec);
            tvSpec.setTextSize(14);
            tvSpec.setTextColor(getResources().getColor(R.color.text_primary));
            tvSpec.setPadding(16, 12, 16, 12);
            row.addView(tvSpec);

            binding.tableSpecs.addView(row);
            index++;
        }
    }

    /**
     * Display Images với ViewPager2 + TabLayout (Dots)
     */
    private void displayImages(Product product) {
        List<String> images = new ArrayList<>();
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            images.addAll(product.getImageUrls());
        } else if (product.getMainImageUrl() != null && !product.getMainImageUrl().isEmpty()) {
            images.add(product.getMainImageUrl());
        }

        if (!images.isEmpty()) {
            imagePagerAdapter = new ProductImagePagerAdapter(this, images);
            binding.viewPagerImages.setAdapter(imagePagerAdapter);
            binding.viewPagerImages.setVisibility(View.VISIBLE);

            // Setup dots indicator
            new TabLayoutMediator(binding.tabDots, binding.viewPagerImages, (tab, position) -> {
                // Empty - tabs used as dots
            }).attach();

            binding.tabDots.setVisibility(images.size() > 1 ? View.VISIBLE : View.GONE);
        } else {
            binding.viewPagerImages.setVisibility(View.VISIBLE);
            binding.tabDots.setVisibility(View.GONE);
        }
    }

    private void loadReviews() {
        reviewAdapter = new ReviewAdapter(this);
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);

        productViewModel.getProductReviews(productId).observe(this, reviews -> {
            if (reviews != null && !reviews.isEmpty()) {
                // Lấy 3 review mới nhất
                List<com.example.gaminggear.model.Review> latest = reviews.size() > 3
                        ? reviews.subList(0, 3)
                        : reviews;
                reviewAdapter.setReviews(latest);
                binding.cardReviews.setVisibility(View.VISIBLE);
            } else {
                binding.cardReviews.setVisibility(View.GONE);
            }
        });
    }

    private void loadRelatedProducts(String category) {
        binding.rvRelated.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        productViewModel.getProductsByCategory(category).observe(this, products -> {
            if (products != null) {
                // Remove current product from list
                List<Product> related = new ArrayList<>();
                for (Product p : products) {
                    if (!p.getId().equals(productId)) {
                        related.add(p);
                    }
                }

                relatedAdapter = new RelatedProductsAdapter(this, related, product -> {
                    // Navigate to detail of clicked product
                    Intent intent = new Intent(ProductDetailActivityGearVN.this, ProductDetailActivityGearVN.class);
                    intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
                    startActivity(intent);
                    finish(); // Finish current activity to avoid stack buildup
                });
                binding.rvRelated.setAdapter(relatedAdapter);
            }
        });
    }

    // ==================== ACTION METHODS ====================

    /**
     * Thêm sản phẩm vào giỏ hàng
     * @param buyNow true = Thêm vào giỏ + Chuyển sang CartActivity, false = Chỉ thêm vào giỏ
     */
    private void addToCart(boolean buyNow) {
        if (currentProduct == null) return;

        // Kiểm tra stock
        if (currentProduct.getStock() == 0) {
            Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = SharedPrefsManager.getInstance(this).getUserId();
        if (userId == null) {
            userId = Constants.GUEST_USER_ID;
            android.util.Log.d("ProductDetail", "Using guest cart");
        }

        String imageUrl = currentProduct.getImageUrls() != null && !currentProduct.getImageUrls().isEmpty()
                ? currentProduct.getImageUrls().get(0)
                : (currentProduct.getMainImageUrl() != null ? currentProduct.getMainImageUrl() : "");

        CartItem cartItem = new CartItem(
                userId,
                currentProduct.getId(),
                currentProduct.getName(),
                imageUrl,
                currentProduct.getPrice(),
                1
        );

        cartViewModel.addToCart(cartItem).observe(this, result -> {
            if ("success".equals(result)) {
                if (buyNow) {
                    Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                    // Navigate to MainActivity and switch to Cart tab
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("navigate_to", "cart");
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Lỗi: " + result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Toggle Wishlist (Yêu thích)
     * Logic: Kiểm tra trạng thái isFavorite từ FavoritesManager
     * - true -> Icon tim đỏ (R.drawable.ic_favorite_filled)
     * - false -> Icon viền đen (R.drawable.ic_favorite_border)
     */
    private void toggleWishlist() {
        if (currentProduct == null) return;

        boolean isFavorite = favoritesManager.isFavorite(currentProduct.getId());

        if (isFavorite) {
            // Remove from favorites
            favoritesManager.removeFavorite(currentProduct.getId());
            Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            // Add to favorites
            favoritesManager.addFavorite(currentProduct.getId());
            Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
        }

        updateWishlistIcon();
    }

    private void updateWishlistIcon() {
        if (currentProduct == null) return;

        boolean isFavorite = favoritesManager.isFavorite(currentProduct.getId());

        if (isFavorite) {
            // Icon tim đỏ filled
            binding.ivWishlist.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            // Icon viền đen border
            binding.ivWishlist.setImageResource(R.drawable.ic_favorite_border);
        }
    }

    /**
     * Validate stock và disable/enable nút "Thêm vào giỏ" + "Mua ngay"
     */
    private void validateStock(Product product) {
        if (product.getStock() == 0) {
            binding.btnAddToCart.setEnabled(false);
            binding.btnAddToCart.setAlpha(0.5f);
            binding.btnBuyNow.setEnabled(false);
            binding.btnBuyNow.setAlpha(0.5f);
            Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
        } else {
            binding.btnAddToCart.setEnabled(true);
            binding.btnAddToCart.setAlpha(1.0f);
            binding.btnBuyNow.setEnabled(true);
            binding.btnBuyNow.setAlpha(1.0f);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
