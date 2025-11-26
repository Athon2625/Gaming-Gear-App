package com.example.gaminggear.features.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.MainActivity;
import com.example.gaminggear.databinding.ActivityLoginBinding;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.AuthViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            binding = ActivityLoginBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            
            // Setup Toolbar
            if (binding.toolbar != null) {
                setSupportActionBar(binding.toolbar);
            }

            authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
            prefsManager = SharedPrefsManager.getInstance(this);

            // Test Firebase connection on startup
            testFirebaseConnection();

            // Check if already logged in
            try {
                com.example.gaminggear.utils.AuthManager.SessionType sessionType = 
                    com.example.gaminggear.utils.AuthManager.getCurrentSessionType(this);
                
                if (sessionType == com.example.gaminggear.utils.AuthManager.SessionType.USER) {
                    navigateToMain();
                    return;
                } else if (sessionType == com.example.gaminggear.utils.AuthManager.SessionType.ADMIN) {
                    navigateToAdmin();
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            setupListeners();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void testFirebaseConnection() {
        if (!com.example.gaminggear.utils.AppConfig.USE_FIREBASE) {
            android.util.Log.d("LoginActivity", "🧪 Mock Data mode - Firebase disabled");
            return;
        }
        
        android.util.Log.d("LoginActivity", "🔥 Testing Firebase connection...");
        
        com.example.gaminggear.utils.FirebaseConnectionTest.quickTest(this);
    }

    private void setupListeners() {
        binding.btnLogin.setOnClickListener(v -> handleLogin());
        binding.tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
        
        // DEVELOPER SHORTCUT: Long press to test user session without Firebase
        binding.btnLogin.setOnLongClickListener(v -> {
            android.util.Log.d("LoginActivity", "🧪 Developer shortcut - Bypassing Firebase");
            Toast.makeText(this, "🧪 Test mode - No Firebase needed", Toast.LENGTH_SHORT).show();
            
            String testEmail = "test@user.com";
            String testUserId = "test_user_" + System.currentTimeMillis();
            String testName = "Test User";
            
            // Save user session
            com.example.gaminggear.utils.AuthManager.loginUser(
                this, testUserId, testEmail, testName
            );
            
            Toast.makeText(this, "✅ Welcome " + testName + "!", Toast.LENGTH_SHORT).show();
            
            // Navigate after short delay
            new android.os.Handler().postDelayed(() -> navigateToMain(), 300);
            
            return true;
        });
        
        // DEVELOPER SHORTCUT: Long press register link to test Firebase connection
        binding.tvGoToRegister.setOnLongClickListener(v -> {
            android.util.Log.d("LoginActivity", "🧪 Running full Firebase connection test...");
            
            com.example.gaminggear.utils.FirebaseConnectionTest.testAllServices(
                LoginActivity.this, 
                (success, message) -> {
                    runOnUiThread(() -> {
                        new androidx.appcompat.app.AlertDialog.Builder(LoginActivity.this)
                            .setTitle(success ? "✅ Firebase Test" : "⚠️ Firebase Test")
                            .setMessage(message)
                            .setPositiveButton("OK", null)
                            .show();
                    });
                }
            );
            
            return true;
        });
    }
    
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        if (com.example.gaminggear.utils.AppConfig.USE_FIREBASE) {
            menu.add(0, 1, 0, "🌱 Seed Firebase Data");
        }
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == 1) {
            // Open SetupActivity
            android.util.Log.d("LoginActivity", "🌱 Opening SetupActivity for data seeding");
            Toast.makeText(this, "🌱 Opening Firebase Data Seeder...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, com.example.gaminggear.SetupActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        android.util.Log.d("LoginActivity", "Login attempt - Email: " + email);

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            return;
        }
        binding.tilEmail.setError(null);

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            return;
        }
        binding.tilPassword.setError(null);

        // Check if admin credentials
        if (email.equals("admin@gmail.com") && password.equals("admin123")) {
            android.util.Log.d("LoginActivity", "Admin login detected");
            loginAsAdmin(email);
            return;
        }

        // Show loading
        binding.btnLogin.setEnabled(false);
        binding.btnLogin.setText("Logging in...");

        android.util.Log.d("LoginActivity", "Starting Firebase authentication...");

        authViewModel.login(email, password).observe(this, result -> {
            android.util.Log.d("LoginActivity", "Login result: " + result);
            
            binding.btnLogin.setEnabled(true);
            binding.btnLogin.setText("Login");

            if (result == null) {
                android.util.Log.e("LoginActivity", "Login result is null!");
                Toast.makeText(this, "Login error: No response from server", Toast.LENGTH_LONG).show();
                return;
            }

            if (result.equals("success")) {
                android.util.Log.d("LoginActivity", "✅ Login successful, getting user data...");
                
                try {
                    // Get Firebase user ID immediately
                    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
                    FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                    
                    if (firebaseUser != null) {
                        String userId = firebaseUser.getUid();
                        String displayName = firebaseUser.getDisplayName() != null ? 
                            firebaseUser.getDisplayName() : email.split("@")[0];
                        
                        android.util.Log.d("LoginActivity", "Firebase User - UID: " + userId + ", Email: " + email + ", Name: " + displayName);
                        
                        // Login as user with AuthManager
                        com.example.gaminggear.utils.AuthManager.loginUser(
                            LoginActivity.this, userId, email, displayName
                        );
                        
                        Toast.makeText(this, "✅ Welcome " + displayName + "!", Toast.LENGTH_SHORT).show();
                        
                        // Navigate to main after a short delay
                        new android.os.Handler().postDelayed(() -> navigateToMain(), 300);
                        
                    } else {
                        android.util.Log.e("LoginActivity", "❌ Firebase user is null after successful login!");
                        Toast.makeText(this, "Login error: User data not found. Please try again.", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    android.util.Log.e("LoginActivity", "❌ Error getting Firebase user: " + e.getMessage(), e);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            } else {
                String errorMessage = result.replace("error: ", "");
                android.util.Log.e("LoginActivity", "❌ Login failed: " + errorMessage);
                
                // User-friendly error messages
                if (errorMessage.contains("no user record") || errorMessage.contains("user not found")) {
                    Toast.makeText(this, "❌ Account not found. Please register first.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("password is invalid") || errorMessage.contains("wrong password")) {
                    Toast.makeText(this, "❌ Incorrect password. Please try again.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("network")) {
                    Toast.makeText(this, "❌ Network error. Check your internet connection.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("badly formatted")) {
                    Toast.makeText(this, "❌ Invalid email format.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "❌ Login failed: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    
    private void loginAsAdmin(String email) {
        // Login as admin
        String adminId = "admin_001";
        com.example.gaminggear.utils.AuthManager.loginAdmin(this, adminId, email);
        
        Toast.makeText(this, "Welcome Admin!", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(this, com.example.gaminggear.features.admin.AdminActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void navigateToAdmin() {
        Intent intent = new Intent(this, com.example.gaminggear.features.admin.AdminActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
