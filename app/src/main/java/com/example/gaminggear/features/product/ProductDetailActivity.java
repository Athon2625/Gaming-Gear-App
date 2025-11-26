package com.example.gaminggear.features.product;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gaminggear.R;
import com.example.gaminggear.adapter.CommentAdapter;
import com.example.gaminggear.adapter.ProductImagePagerAdapter;
import com.example.gaminggear.adapter.RelatedProductsAdapter;
import com.example.gaminggear.adapter.ReviewAdapter;
import com.example.gaminggear.databinding.ActivityProductDetailBinding;
import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.model.Comment;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.model.Review;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.FavoritesManager;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.CartViewModel;
import com.example.gaminggear.viewmodel.CommentViewModel;
import com.example.gaminggear.viewmodel.ProductViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private CommentViewModel commentViewModel;
    private ReviewAdapter reviewAdapter;
    private CommentAdapter commentAdapter;
    private RelatedProductsAdapter relatedAdapter;
    private ProductImagePagerAdapter imagePagerAdapter;
    private String productId;
    private Product currentProduct;
    private FavoritesManager favoritesManager;
    private String currentUserId;
    private String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        android.util.Log.d("ProductDetail", "📦 onCreate - Received Product ID: " + productId);
        
        if (productId == null) {
            android.util.Log.e("ProductDetail", "❌ Product ID is NULL! Cannot load product.");
            Toast.makeText(this, "Lỗi: Không có ID sản phẩm", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        commentViewModel = new ViewModelProvider(this).get(CommentViewModel.class);
        favoritesManager = FavoritesManager.getInstance(this);
        
        currentUserId = SharedPrefsManager.getInstance(this).getUserId();
        currentUserName = SharedPrefsManager.getInstance(this).getUserName();

        setupToolbar();
        setupImagePager();
        setupRelated();
        setupReviews();
        setupComments();
        setupButtons();
        loadProductDetail();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        androidx.appcompat.app.ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupImagePager() {
        imagePagerAdapter = new ProductImagePagerAdapter(this, new ArrayList<>());
        binding.viewPagerImages.setAdapter(imagePagerAdapter);
        // dots
        new TabLayoutMediator(binding.tabDots, binding.viewPagerImages, (tab, position) -> {
            // empty - using tab as dot only
        }).attach();
    }

    private void setupRelated() {
        binding.rvRelated.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        relatedAdapter = new RelatedProductsAdapter(this, new ArrayList<>(), product -> {
            // open product detail for clicked product
            android.content.Intent intent = new android.content.Intent(ProductDetailActivity.this, ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            ProductDetailActivity.this.startActivity(intent);
        });
        binding.rvRelated.setAdapter(relatedAdapter);
    }

    private void setupReviews() {
        reviewAdapter = new ReviewAdapter(this);
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);

        binding.btnPostReview.setOnClickListener(v -> postReview());
    }

    private void setupComments() {
        commentAdapter = new CommentAdapter(this, new CommentAdapter.OnCommentActionListener() {
            @Override
            public void onReplyClick(Comment comment) {
                showReplyDialog(comment);
            }

            @Override
            public void onDeleteClick(Comment comment) {
                showDeleteCommentDialog(comment);
            }
        });
        binding.rvComments.setLayoutManager(new LinearLayoutManager(this));
        binding.rvComments.setAdapter(commentAdapter);

        binding.btnPostComment.setOnClickListener(v -> postComment(null));
        
        loadComments();
    }

    private void setupButtons() {
        binding.fabAddToCart.setOnClickListener(v -> addToCart());
        binding.ivFavorite.setOnClickListener(v -> toggleFavorite());

        // expand description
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

    private void loadProductDetail() {
        android.util.Log.d("ProductDetail", "🔍 Loading product with ID: " + productId);
        
        if (productId == null || productId.trim().isEmpty()) {
            android.util.Log.e("ProductDetail", "❌ Product ID is NULL or EMPTY!");
            Toast.makeText(this, "Lỗi: Không có ID sản phẩm", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        try {
            productViewModel.getProductById(productId).observe(this, product -> {
                android.util.Log.d("ProductDetail", "📦 Observer triggered for ID: " + productId);
                
                if (product != null) {
                    android.util.Log.d("ProductDetail", "✅ Product loaded successfully!");
                    android.util.Log.d("ProductDetail", "  📝 Name: " + product.getName());
                    android.util.Log.d("ProductDetail", "  💰 Price: " + product.getPrice());
                    android.util.Log.d("ProductDetail", "  📸 Images: " + (product.getImageUrls() != null ? product.getImageUrls().size() : 0));
                    android.util.Log.d("ProductDetail", "  🖼️ Main Image: " + product.getMainImageUrl());
                    android.util.Log.d("ProductDetail", "  📊 Stock: " + product.getStock());
                    android.util.Log.d("ProductDetail", "  ⭐ Rating: " + product.getRating());
                    android.util.Log.d("ProductDetail", "  🏷️ Brand: " + product.getBrand());
                    android.util.Log.d("ProductDetail", "  📄 Description: " + (product.getDescription() != null ? product.getDescription().substring(0, Math.min(50, product.getDescription().length())) : "null"));
                    
                    currentProduct = product;
                    
                    // Ensure UI update on main thread
                    runOnUiThread(() -> {
                        displayProduct(product);
                        loadReviews();
                        if (product.getCategory() != null) {
                            loadRelated(product.getCategory());
                        }
                    });
                } else {
                    android.util.Log.e("ProductDetail", "❌ Product is NULL for ID: " + productId);
                    android.util.Log.e("ProductDetail", "❌ This means Firestore returned no data!");
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Không tìm thấy sản phẩm với ID: " + productId, Toast.LENGTH_LONG).show();
                        finish();
                    });
                }
            });
        } catch (Exception e) {
            android.util.Log.e("ProductDetail", "❌ Exception in loadProductDetail: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi tải sản phẩm: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void displayProduct(Product product) {
        android.util.Log.d("ProductDetail", "🎯 START displayProduct: " + product.getName());
        
        if (product == null) {
            android.util.Log.e("ProductDetail", "❌ Product is NULL in displayProduct!");
            Toast.makeText(this, "Lỗi: Sản phẩm không tồn tại", Toast.LENGTH_LONG).show();
            return;
        }
        
        try {
            // Test binding
            if (binding == null) {
                android.util.Log.e("ProductDetail", "❌ BINDING IS NULL!");
                Toast.makeText(this, "Lỗi: Không thể hiển thị giao diện", Toast.LENGTH_LONG).show();
                return;
            }
            
            android.util.Log.d("ProductDetail", "✅ Binding OK, setting product name...");
            
            // Set product name with null check
            String productName = product.getName() != null ? product.getName() : "Không có tên";
            binding.tvProductName.setText(productName);
            binding.tvProductName.setVisibility(View.VISIBLE);
            android.util.Log.d("ProductDetail", "✅ Product name set: " + productName);

            // Set price with null check
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            String priceText = formatter.format(product.getPrice()) + "đ";
            android.util.Log.d("ProductDetail", "💰 Setting price: " + priceText);
            binding.tvProductPrice.setText(priceText);
            binding.tvProductPrice.setVisibility(View.VISIBLE);

            // Set description with null check
            String description = product.getDescription() != null && !product.getDescription().isEmpty() 
                ? product.getDescription() 
                : "Chưa có mô tả sản phẩm.";
            android.util.Log.d("ProductDetail", "📝 Setting description...");
            binding.tvProductDescription.setText(description);
            binding.tvProductDescription.setVisibility(View.VISIBLE);
            binding.tvProductDescription.setMaxLines(3);
            
            // Set brand with null check
            String brand = product.getBrand() != null && !product.getBrand().isEmpty() 
                ? product.getBrand() 
                : "N/A";
            android.util.Log.d("ProductDetail", "🏷️ Setting brand: " + brand);
            binding.tvBrand.setText(brand);
            binding.tvBrand.setVisibility(View.VISIBLE);
        
        // Stock validation with visibility
        int stock = product.getStock();
        android.util.Log.d("ProductDetail", "📦 Setting stock: " + stock);
        
        if (stock == 0) {
            binding.tvStock.setText("Hết hàng");
            binding.tvStock.setTextColor(getResources().getColor(R.color.error));
            binding.fabAddToCart.setEnabled(false);
            binding.fabAddToCart.setAlpha(0.5f);
        } else if (stock < 10) {
            binding.tvStock.setText(String.format(Locale.US, "Còn %d sản phẩm", stock));
            binding.tvStock.setTextColor(getResources().getColor(R.color.warning));
            binding.fabAddToCart.setEnabled(true);
            binding.fabAddToCart.setAlpha(1.0f);
        } else {
            binding.tvStock.setText(String.format(Locale.US, "Còn %d sản phẩm", stock));
            binding.tvStock.setTextColor(getResources().getColor(R.color.success));
            binding.fabAddToCart.setEnabled(true);
            binding.fabAddToCart.setAlpha(1.0f);
        }
        binding.tvStock.setVisibility(View.VISIBLE);

        // Set rating with visibility
        android.util.Log.d("ProductDetail", "⭐ Setting rating: " + product.getRating());
        binding.ratingBar.setRating((float) product.getRating());
        binding.ratingBar.setVisibility(View.VISIBLE);
        binding.tvRating.setVisibility(View.VISIBLE);

        // image pager with better null handling
        List<String> images = new ArrayList<>();
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            images.addAll(product.getImageUrls());
        } else if (product.getMainImageUrl() != null && !product.getMainImageUrl().isEmpty()) {
            images.add(product.getMainImageUrl());
        }
        
        android.util.Log.d("ProductDetail", "📸 Image URLs to load: " + images.size());
        for (int i = 0; i < images.size(); i++) {
            android.util.Log.d("ProductDetail", "  [" + i + "] " + images.get(i));
        }
        
        if (!images.isEmpty()) {
            android.util.Log.d("ProductDetail", "Creating image adapter with " + images.size() + " images");
            imagePagerAdapter = new ProductImagePagerAdapter(this, images);
            binding.viewPagerImages.setAdapter(imagePagerAdapter);
            binding.viewPagerImages.setVisibility(View.VISIBLE);
            binding.tabDots.setVisibility(images.size() > 1 ? View.VISIBLE : View.GONE);
        } else {
            android.util.Log.w("ProductDetail", "⚠️ No images available");
            // Keep the pager visible but empty or with placeholder
            binding.viewPagerImages.setVisibility(View.VISIBLE);
            binding.tabDots.setVisibility(View.GONE);
        }

        // specs table
        android.util.Log.d("ProductDetail", "Populating specs...");
        populateSpecs(product.getTechSpecs());

        // favorite state
        android.util.Log.d("ProductDetail", "Updating favorite icon...");
        updateFavoriteIcon();
        
        android.util.Log.d("ProductDetail", "🎯 END displayProduct - SUCCESS!");
        android.util.Log.d("ProductDetail", "================================================");
        
        // Show brief confirmation (for debugging - remove in production)
        Toast.makeText(this, "Đã tải: " + productName, Toast.LENGTH_SHORT).show();
        
        } catch (Exception e) {
            android.util.Log.e("ProductDetail", "❌ ERROR in displayProduct: " + e.getMessage(), e);
            e.printStackTrace();
            Toast.makeText(this, "Lỗi hiển thị sản phẩm: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void populateSpecs(List<String> specs) {
        binding.llSpecsTable.removeAllViews();
        if (specs == null || specs.isEmpty()) {
            TextView t = new TextView(this);
            t.setText("Không có thông số kỹ thuật.");
            t.setTextColor(getResources().getColor(R.color.text_secondary));
            binding.llSpecsTable.addView(t);
            return;
        }

        for (String s : specs) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_spec_row, binding.llSpecsTable, false);
            TextView tvSpec = row.findViewById(R.id.tvSpec);
            tvSpec.setText("• " + s);
            binding.llSpecsTable.addView(row);
        }
    }

    private void loadRelated(String category) {
        productViewModel.getProductsByCategory(category).observe(this, products -> {
            if (products != null) {
                // remove current product from related list
                List<Product> related = new ArrayList<>();
                for (Product p : products) {
                    if (!p.getId().equals(productId)) related.add(p);
                }
                relatedAdapter = new RelatedProductsAdapter(this, related, product -> {
                    // open the same activity with new product id via intent
                    Bundle b = new Bundle();
                    b.putString(Constants.EXTRA_PRODUCT_ID, product.getId());
                    ProductDetailActivity.this.startActivity(new android.content.Intent(this, ProductDetailActivity.class).putExtras(b));
                });
                binding.rvRelated.setAdapter(relatedAdapter);
            }
        });
    }

    private void loadReviews() {
        productViewModel.getProductReviews(productId).observe(this, reviews -> {
            if (reviews != null && !reviews.isEmpty()) {
                reviewAdapter.setReviews(reviews);
                binding.tvReviewsTitle.setVisibility(View.VISIBLE);
                binding.rvReviews.setVisibility(View.VISIBLE);
            } else {
                binding.tvReviewsTitle.setVisibility(View.GONE);
                binding.rvReviews.setVisibility(View.GONE);
            }
        });
    }

    private void postReview() {
        String userId = SharedPrefsManager.getInstance(this).getUserId();
        if (userId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        String text = binding.etReview.getText().toString().trim();
        double rating = binding.ratingBarComposer.getRating();
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(this, "Vui lòng nhập nội dung đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        Review review = new Review(productId, userId, SharedPrefsManager.getInstance(this).getUserName(), rating, text);
        productViewModel.addReview(review).observe(this, result -> {
            if ("success".equals(result)) {
                Toast.makeText(this, "Đã gửi đánh giá", Toast.LENGTH_SHORT).show();
                binding.etReview.setText("");
                binding.ratingBarComposer.setRating(5);
                loadReviews();
            } else {
                Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToCart() {
        if (currentProduct == null) return;
        
        // Stock validation
        if (currentProduct.getStock() == 0) {
            Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = SharedPrefsManager.getInstance(this).getUserId();
        if (userId == null) {
            // fallback to guest cart for not logged-in users
            userId = com.example.gaminggear.utils.Constants.GUEST_USER_ID;
            Toast.makeText(this, "Đã thêm vào giỏ hàng (khách)", Toast.LENGTH_SHORT).show();
        }

        String imageUrl = currentProduct.getImageUrls() != null && !currentProduct.getImageUrls().isEmpty()
                ? currentProduct.getImageUrls().get(0) : "";

        CartItem cartItem = new CartItem(userId, currentProduct.getId(), currentProduct.getName(),
                imageUrl, currentProduct.getPrice(), 1);
        cartViewModel.addToCart(cartItem).observe(this, result -> {
            if ("success".equals(result)) {
                Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite() {
        if (currentProduct == null) return;
        if (favoritesManager.isFavorite(currentProduct.getId())) {
            favoritesManager.removeFavorite(currentProduct.getId());
            Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            favoritesManager.addFavorite(currentProduct.getId());
            Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
        }
        updateFavoriteIcon();
    }

    private void updateFavoriteIcon() {
        if (currentProduct == null) return;
        boolean fav = favoritesManager.isFavorite(currentProduct.getId());
        binding.ivFavorite.setImageResource(fav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
    }

    private void loadComments() {
        commentViewModel.getProductComments(productId).observe(this, comments -> {
            if (comments != null) {
                commentAdapter.setComments(comments);
            }
        });
    }

    private void postComment(String parentCommentId) {
        String commentText = binding.etComment.getText().toString().trim();
        
        if (TextUtils.isEmpty(commentText)) {
            Toast.makeText(this, "Vui lòng nhập bình luận", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để bình luận", Toast.LENGTH_SHORT).show();
            return;
        }

        Comment comment = new Comment();
        comment.setProductId(productId);
        comment.setUserId(currentUserId);
        comment.setUserName(currentUserName != null ? currentUserName : "User");
        comment.setText(commentText);
        comment.setCreatedAt(System.currentTimeMillis());
        comment.setParentCommentId(parentCommentId);

        commentViewModel.addComment(comment).observe(this, result -> {
            if (result.startsWith("success")) {
                Toast.makeText(this, "Đã đăng bình luận!", Toast.LENGTH_SHORT).show();
                binding.etComment.setText("");
                loadComments();
            } else {
                Toast.makeText(this, "Lỗi: " + result, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showReplyDialog(Comment parentComment) {
        if (currentUserId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để trả lời", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Trả lời bình luận của " + parentComment.getUserName());

        final EditText input = new EditText(this);
        input.setHint("Nhập câu trả lời...");
        input.setPadding(48, 32, 48, 32);
        builder.setView(input);

        builder.setPositiveButton("Gửi", (dialog, which) -> {
            String replyText = input.getText().toString().trim();
            if (!TextUtils.isEmpty(replyText)) {
                Comment reply = new Comment();
                reply.setProductId(productId);
                reply.setUserId(currentUserId);
                reply.setUserName(currentUserName != null ? currentUserName : "User");
                reply.setText(replyText);
                reply.setCreatedAt(System.currentTimeMillis());
                reply.setParentCommentId(parentComment.getId());

                commentViewModel.addComment(reply).observe(this, result -> {
                    if (result.startsWith("success")) {
                        Toast.makeText(this, "Đã trả lời!", Toast.LENGTH_SHORT).show();
                        loadComments();
                    } else {
                        Toast.makeText(this, "Lỗi: " + result, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showDeleteCommentDialog(Comment comment) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa bình luận")
                .setMessage("Bạn có chắc muốn xóa bình luận này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    commentViewModel.deleteComment(comment.getId()).observe(this, result -> {
                        if (result.startsWith("success")) {
                            Toast.makeText(this, "Đã xóa bình luận", Toast.LENGTH_SHORT).show();
                            loadComments();
                        } else {
                            Toast.makeText(this, "Lỗi: " + result, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
