package com.example.gaminggear;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.databinding.ActivityMainBinding;
import com.example.gaminggear.features.auth.LoginActivity;
import com.example.gaminggear.features.cart.CartFragment;
import com.example.gaminggear.features.favorites.FavoritesFragment;
import com.example.gaminggear.features.home.HomeFragment;
import com.example.gaminggear.features.profile.ProfileFragment;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.CartViewModel;
import com.google.android.material.badge.BadgeDrawable;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private CartViewModel cartViewModel;
    private BadgeDrawable cartBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        android.util.Log.d("MainActivity", "onCreate started");
        
        try {
            binding = ActivityMainBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            android.util.Log.d("MainActivity", "View binding set");

            // Check session type
            com.example.gaminggear.utils.AuthManager.SessionType sessionType = 
                com.example.gaminggear.utils.AuthManager.getCurrentSessionType(this);
            
            android.util.Log.d("MainActivity", "Current session type: " + sessionType);

            // Check if user session (not admin)
            if (sessionType != com.example.gaminggear.utils.AuthManager.SessionType.USER) {
                // Not a user session - redirect to login
                android.util.Log.d("MainActivity", "Not USER session (type: " + sessionType + ") - redirecting to LoginActivity");
                startActivity(new android.content.Intent(this, LoginActivity.class));
                finish();
                return;
            }

            android.util.Log.d("MainActivity", "✅ User session verified - Loading home screen");
            Toast.makeText(this, com.example.gaminggear.utils.AppConfig.getModeEmoji() + " " + 
                com.example.gaminggear.utils.AppConfig.getMode(), Toast.LENGTH_SHORT).show();

            // Initialize CartViewModel
            cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

            setupBottomNavigation();
            android.util.Log.d("MainActivity", "Bottom nav setup");
            
            setupCartBadge();
            android.util.Log.d("MainActivity", "Cart badge setup");

            // Load HomeFragment by default - delay to ensure everything is ready
            if (savedInstanceState == null) {
                new android.os.Handler().postDelayed(() -> {
                    try {
                        loadFragment(new HomeFragment());
                        android.util.Log.d("MainActivity", "HomeFragment loaded");
                    } catch (Exception e) {
                        android.util.Log.e("MainActivity", "Error loading fragment: " + e.getMessage(), e);
                        Toast.makeText(MainActivity.this, "Error loading home", Toast.LENGTH_SHORT).show();
                    }
                }, 100);
            }
        } catch (Exception e) {
            e.printStackTrace();
            android.util.Log.e("MainActivity", "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_favorites) {
                selectedFragment = new FavoritesFragment();
            } else if (itemId == R.id.nav_cart) {
                selectedFragment = new CartFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
    
    private void setupCartBadge() {
        try {
            cartBadge = binding.bottomNavigationView.getOrCreateBadge(R.id.nav_cart);
            cartBadge.setBackgroundColor(getResources().getColor(R.color.red_primary));
            cartBadge.setBadgeTextColor(getResources().getColor(android.R.color.white));
            cartBadge.setVisible(false);
            
            // Observe cart items to update badge
            String userId = SharedPrefsManager.getInstance(this).getUserId();
            if (userId == null) {
                userId = Constants.GUEST_USER_ID;
            }
            
            cartViewModel.getCartItems(userId).observe(this, cartItems -> {
                if (cartItems != null && !cartItems.isEmpty()) {
                    int totalItems = 0;
                    for (com.example.gaminggear.model.CartItem item : cartItems) {
                        totalItems += item.getQuantity();
                    }
                    cartBadge.setNumber(totalItems);
                    cartBadge.setVisible(true);
                } else {
                    cartBadge.setVisible(false);
                }
            });
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error setting up cart badge: " + e.getMessage());
        }
    }

    /**
     * Navigate to Home tab - called from other fragments
     */
    public void navigateToHomeTab() {
        binding.bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
