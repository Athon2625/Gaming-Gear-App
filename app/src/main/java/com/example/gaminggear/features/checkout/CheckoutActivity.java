package com.example.gaminggear.features.checkout;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.databinding.ActivityCheckoutBinding;
import com.example.gaminggear.features.address.AddressListActivity;
import com.example.gaminggear.model.Address;
import com.example.gaminggear.model.CartItem;
import com.example.gaminggear.model.Order;
import com.example.gaminggear.model.PromoCode;
import com.example.gaminggear.repository.PromoCodeRepository;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.AddressViewModel;
import com.example.gaminggear.viewmodel.CartViewModel;
import com.example.gaminggear.viewmodel.OrderViewModel;
// Firebase imports commented out - using mock data
// import com.google.firebase.auth.FirebaseAuth;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private ActivityCheckoutBinding binding;
    private CartViewModel cartViewModel;
    private AddressViewModel addressViewModel;
    private OrderViewModel orderViewModel;
    private PromoCodeRepository promoCodeRepository;
    private String userId;
    private List<CartItem> cartItems = new ArrayList<>();
    private Address shippingAddress;
    private String paymentMethod = Constants.PAYMENT_COD;
    private double subtotal = 0;
    private double shippingFee = Constants.SHIPPING_FEE;
    private double discount = 0;
    private PromoCode appliedPromo = null;
    private double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        addressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        promoCodeRepository = new PromoCodeRepository();
        
        userId = SharedPrefsManager.getInstance(this).getUserId();
        // Firebase auth disabled - using mock data
        // if (userId == null && FirebaseAuth.getInstance().getCurrentUser() != null) {
        //     userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        // }        setupToolbar();
        setupButtons();
        loadCartItems();
        loadDefaultAddress();
        setupPaymentMethods();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Checkout");
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupButtons() {
        binding.btnChangeAddress.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddressListActivity.class);
            startActivity(intent);
        });

        binding.btnApplyPromo.setOnClickListener(v -> applyPromoCode());

        binding.btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadCartItems() {
        if (userId == null) return;

        cartViewModel.getCartItems(userId).observe(this, items -> {
            if (items != null) {
                cartItems = items;
                cartViewModel.calculateCartTotal(items);
                cartViewModel.getCartTotal().observe(this, totalAmount -> {
                    subtotal = totalAmount;
                    this.total = subtotal + shippingFee - discount;
                    updateOrderSummary();
                });
            }
        });
    }

    private void loadDefaultAddress() {
        if (userId == null) return;

        addressViewModel.getDefaultAddress(userId).observe(this, address -> {
            if (address != null) {
                shippingAddress = address;
                displayAddress(address);
            } else {
                binding.tvNoAddress.setVisibility(View.VISIBLE);
                binding.cardAddress.setVisibility(View.GONE);
            }
        });
    }

    private void displayAddress(Address address) {
        binding.tvNoAddress.setVisibility(View.GONE);
        binding.cardAddress.setVisibility(View.VISIBLE);
        binding.tvFullName.setText(address.getFullName());
        binding.tvPhone.setText(address.getPhone());
        binding.tvAddress.setText(address.getFullAddress());
    }

    private void setupPaymentMethods() {
        binding.rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton radioButton = findViewById(checkedId);
            if (radioButton != null) {
                paymentMethod = radioButton.getTag().toString();
            }
        });
    }

    private void updateOrderSummary() {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        binding.tvSubtotal.setText(formatter.format(subtotal) + "đ");
        binding.tvShippingFee.setText(formatter.format(shippingFee) + "đ");
        
        if (discount > 0) {
            binding.tvDiscountLabel.setVisibility(View.VISIBLE);
            binding.tvDiscount.setVisibility(View.VISIBLE);
            binding.tvDiscount.setText("-" + formatter.format(discount) + "đ");
        } else {
            binding.tvDiscountLabel.setVisibility(View.GONE);
            binding.tvDiscount.setVisibility(View.GONE);
        }
        
        binding.tvTotal.setText(formatter.format(total) + "đ");
    }

    private void applyPromoCode() {
        String code = binding.etPromoCode.getText().toString().trim();
        if (code.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã khuyến mãi", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnApplyPromo.setEnabled(false);
        binding.btnApplyPromo.setText("Checking...");

        promoCodeRepository.validatePromoCode(code, subtotal).observe(this, promo -> {
            binding.btnApplyPromo.setEnabled(true);
            binding.btnApplyPromo.setText("Apply");

            if (promo != null) {
                appliedPromo = promo;
                discount = promo.calculateDiscount(subtotal);
                total = subtotal + shippingFee - discount;
                
                binding.tvPromoSuccess.setVisibility(View.VISIBLE);
                binding.tvPromoSuccess.setText("✓ Đã áp dụng mã " + promo.getCode() + " (Giảm " + 
                    NumberFormat.getInstance(new Locale("vi", "VN")).format(discount) + "đ)");
                
                updateOrderSummary();
                Toast.makeText(this, "Thành công! Giảm " + 
                    NumberFormat.getInstance(new Locale("vi", "VN")).format(discount) + "đ", 
                    Toast.LENGTH_SHORT).show();
            } else {
                binding.tvPromoSuccess.setVisibility(View.GONE);
                Toast.makeText(this, "Mã khuyến mãi không hợp lệ hoặc đã hết hạn", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void placeOrder() {
        if (shippingAddress == null) {
            Toast.makeText(this, "Please select a shipping address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnPlaceOrder.setEnabled(false);
        binding.btnPlaceOrder.setText("Placing order...");

        Order order = new Order(userId, cartItems, subtotal, shippingFee, paymentMethod, shippingAddress);
        if (appliedPromo != null) {
            order.setPromoCode(appliedPromo.getCode());
            order.setDiscount(discount);
            order.setTotal(total);
        }
        orderViewModel.createOrder(order).observe(this, result -> {
            
            binding.btnPlaceOrder.setEnabled(true);
            binding.btnPlaceOrder.setText("Place Order");

            if (result.startsWith("success")) {
                String orderId = result.replace("success: ", "");
                
                // Clear cart after successful order
                cartViewModel.clearCart(userId).observe(this, clearResult -> {
                    Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
                    finish();
                });
            } else {
                Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDefaultAddress();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
