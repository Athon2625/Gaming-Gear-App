package com.example.gaminggear.features.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.databinding.ActivityRegisterBinding;
import com.example.gaminggear.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Test Firestore connection on startup
        testFirestoreConnection();

        setupListeners();
    }
    
    private void testFirestoreConnection() {
        if (!com.example.gaminggear.utils.AppConfig.USE_FIREBASE) {
            android.util.Log.d("RegisterActivity", "🧪 Mock Data mode - Firestore disabled");
            return;
        }
        
        android.util.Log.d("RegisterActivity", "🔥 Testing Firestore connection for user creation...");
        
        try {
            com.google.firebase.firestore.FirebaseFirestore firestore = 
                com.google.firebase.firestore.FirebaseFirestore.getInstance();
            
            if (firestore != null) {
                android.util.Log.d("RegisterActivity", "✅ Firestore instance ready for user registration");
            } else {
                android.util.Log.e("RegisterActivity", "❌ Firestore instance is null!");
                Toast.makeText(this, "⚠️ Database error. Registration may fail.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            android.util.Log.e("RegisterActivity", "❌ Firestore error: " + e.getMessage(), e);
            Toast.makeText(this, "⚠️ Database initialization failed", Toast.LENGTH_LONG).show();
        }
    }

    private void setupListeners() {
        binding.btnRegister.setOnClickListener(v -> handleRegister());
        binding.tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        android.util.Log.d("RegisterActivity", "Register attempt - Name: " + name + ", Email: " + email);

        if (TextUtils.isEmpty(name)) {
            binding.tilName.setError("Name is required");
            return;
        }
        binding.tilName.setError(null);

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

        if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError("Please confirm your password");
            return;
        }
        binding.tilConfirmPassword.setError(null);

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Show loading
        binding.btnRegister.setEnabled(false);
        binding.btnRegister.setText("Creating account...");

        android.util.Log.d("RegisterActivity", "Starting Firebase registration...");

        authViewModel.register(email, password, name).observe(this, result -> {
            android.util.Log.d("RegisterActivity", "Registration result: " + result);
            
            binding.btnRegister.setEnabled(true);
            binding.btnRegister.setText("Register");

            if (result == null) {
                android.util.Log.e("RegisterActivity", "Registration result is null!");
                Toast.makeText(this, "❌ Registration error: No response", Toast.LENGTH_LONG).show();
                return;
            }

            if (result.equals("success")) {
                android.util.Log.d("RegisterActivity", "✅ Registration successful!");
                Toast.makeText(this, "✅ Account created successfully! Please login", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                String errorMessage = result.replace("error: ", "");
                android.util.Log.e("RegisterActivity", "❌ Registration failed: " + errorMessage);
                
                // User-friendly error messages
                if (errorMessage.contains("email address is already in use")) {
                    Toast.makeText(this, "❌ Email already registered. Please login instead.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("badly formatted")) {
                    Toast.makeText(this, "❌ Invalid email format.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("network")) {
                    Toast.makeText(this, "❌ Network error. Check your internet connection.", Toast.LENGTH_LONG).show();
                } else if (errorMessage.contains("Firestore not initialized")) {
                    Toast.makeText(this, "❌ Database error. Please try again later.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "❌ Registration failed: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
