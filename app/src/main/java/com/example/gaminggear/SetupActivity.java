package com.example.gaminggear;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gaminggear.utils.FirebaseDataSeeder;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * One-time setup activity to populate Firebase with sample products
 * After running this once, you can remove it from your launcher
 */
public class SetupActivity extends AppCompatActivity {
    private static final String TAG = "SetupActivity";
    private TextView tvStatus;
    private int successCount = 0;
    private int failCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        Button btnAddProducts = findViewById(R.id.btnAddProducts);
        Button btnGoToApp = findViewById(R.id.btnGoToApp);

        // Initialize Firebase
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "Firebase initialized");
            }
        } catch (Exception e) {
            Log.e(TAG, "Firebase init error", e);
            Toast.makeText(this, "Firebase init error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        btnAddProducts.setOnClickListener(v -> {
            v.setEnabled(false); // Prevent multiple clicks
            btnGoToApp.setEnabled(false);
            successCount = 0;
            failCount = 0;
            
            try {
                FirebaseDataSeeder seeder = new FirebaseDataSeeder(this, new FirebaseDataSeeder.SeedCallback() {
                    @Override
                    public void onProductAdded(String productName) {
                        successCount++;
                        runOnUiThread(() -> {
                            Toast.makeText(SetupActivity.this, 
                                "✓ Đã thêm: " + productName + " (" + successCount + "/12)", 
                                Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onProductFailed(String productName, String error) {
                        failCount++;
                        runOnUiThread(() -> {
                            Toast.makeText(SetupActivity.this, 
                                "✗ Lỗi: " + productName + " - " + error, 
                                Toast.LENGTH_LONG).show();
                            Log.e(TAG, "Failed to add " + productName + ": " + error);
                        });
                    }

                    @Override
                    public void onComplete(int success, int failed) {
                        runOnUiThread(() -> {
                            String message = "Hoàn tất! Thành công: " + success + ", Thất bại: " + failed;
                            Toast.makeText(SetupActivity.this, message, Toast.LENGTH_LONG).show();
                            
                            if (success > 0) {
                                btnGoToApp.setEnabled(true);
                            } else {
                                btnAddProducts.setEnabled(true);
                                Toast.makeText(SetupActivity.this, 
                                    "Vui lòng kiểm tra:\n1. Internet connection\n2. Firebase Console đã bật Firestore\n3. Xem logcat để biết lỗi chi tiết", 
                                    Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                });
                
                seeder.seedProducts();
                
            } catch (Exception e) {
                Log.e(TAG, "Error starting seeder", e);
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
                v.setEnabled(true);
            }
        });

        btnGoToApp.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Check if products already exist
        checkExistingProducts();
    }

    private void checkExistingProducts() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("products")
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            Toast.makeText(this, "✓ Sản phẩm đã tồn tại trong database", Toast.LENGTH_SHORT).show();
                            findViewById(R.id.btnGoToApp).setEnabled(true);
                        } else {
                            Log.d(TAG, "No existing products found");
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Firebase check failed", e);
                        Toast.makeText(this, "⚠️ Lỗi kết nối Firebase:\n" + e.getMessage() + 
                            "\n\nHãy đảm bảo đã bật Firestore trong Firebase Console!", 
                            Toast.LENGTH_LONG).show();
                    });
        } catch (Exception e) {
            Log.e(TAG, "Firebase not configured", e);
            Toast.makeText(this, "⚠️ Firebase chưa được cấu hình", Toast.LENGTH_SHORT).show();
        }
    }
}
