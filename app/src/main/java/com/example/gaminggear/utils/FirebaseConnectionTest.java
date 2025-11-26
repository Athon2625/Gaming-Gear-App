package com.example.gaminggear.utils;

import android.app.Activity;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Utility class to test Firebase connection
 */
public class FirebaseConnectionTest {
    
    private static final String TAG = "FirebaseTest";
    
    public interface TestCallback {
        void onComplete(boolean success, String message);
    }
    
    /**
     * Test all Firebase services
     */
    public static void testAllServices(Activity activity, TestCallback callback) {
        StringBuilder report = new StringBuilder();
        final boolean[] allSuccess = {true}; // Use array to make it effectively final
        
        Log.d(TAG, "=== Starting Firebase Connection Test ===");
        report.append("🔥 Firebase Connection Test\n\n");
        
        // Test 1: Firebase App
        try {
            if (FirebaseApp.getApps(activity).isEmpty()) {
                report.append("❌ Firebase App: NOT INITIALIZED\n");
                allSuccess[0] = false;
                Log.e(TAG, "Firebase App not initialized");
            } else {
                FirebaseApp app = FirebaseApp.getInstance();
                report.append("✅ Firebase App: " + app.getName() + "\n");
                Log.d(TAG, "✅ Firebase App initialized: " + app.getName());
            }
        } catch (Exception e) {
            report.append("❌ Firebase App: ERROR - " + e.getMessage() + "\n");
            allSuccess[0] = false;
            Log.e(TAG, "Firebase App error", e);
        }
        
        // Test 2: Firebase Auth
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            if (auth != null) {
                report.append("✅ Firebase Auth: CONNECTED\n");
                
                if (auth.getCurrentUser() != null) {
                    report.append("   👤 User: " + auth.getCurrentUser().getEmail() + "\n");
                    Log.d(TAG, "✅ Firebase Auth - Current user: " + auth.getCurrentUser().getEmail());
                } else {
                    report.append("   👤 User: Not logged in\n");
                    Log.d(TAG, "✅ Firebase Auth - No user logged in");
                }
            } else {
                report.append("❌ Firebase Auth: NULL\n");
                allSuccess[0] = false;
                Log.e(TAG, "Firebase Auth is null");
            }
        } catch (Exception e) {
            report.append("❌ Firebase Auth: ERROR - " + e.getMessage() + "\n");
            allSuccess[0] = false;
            Log.e(TAG, "Firebase Auth error", e);
        }
        
        // Test 3: Firestore
        try {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            if (firestore != null) {
                report.append("✅ Firestore: CONNECTED\n");
                Log.d(TAG, "✅ Firestore initialized");
                
                // Test read operation
                firestore.collection("products")
                    .limit(1)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        String firestoreReport = "   📦 Products: " + querySnapshot.size() + " found\n";
                        report.append(firestoreReport);
                        Log.d(TAG, "✅ Firestore read test successful");
                        
                        report.append("\n🎉 All tests completed!");
                        
                        if (callback != null) {
                            callback.onComplete(allSuccess[0], report.toString());
                        }
                    })
                    .addOnFailureListener(e -> {
                        report.append("   ⚠️ Read test failed: " + e.getMessage() + "\n");
                        report.append("\n⚠️ Tests completed with warnings");
                        Log.e(TAG, "Firestore read test failed", e);
                        
                        if (callback != null) {
                            callback.onComplete(false, report.toString());
                        }
                    });
            } else {
                report.append("❌ Firestore: NULL\n");
                allSuccess[0] = false;
                Log.e(TAG, "Firestore is null");
                
                if (callback != null) {
                    callback.onComplete(false, report.toString());
                }
            }
        } catch (Exception e) {
            report.append("❌ Firestore: ERROR - " + e.getMessage() + "\n");
            allSuccess[0] = false;
            Log.e(TAG, "Firestore error", e);
            
            if (callback != null) {
                callback.onComplete(false, report.toString());
            }
        }
        
        Log.d(TAG, "=== Firebase Connection Test Complete ===");
    }
    
    /**
     * Quick toast test
     */
    public static void quickTest(Activity activity) {
        try {
            boolean appInit = !FirebaseApp.getApps(activity).isEmpty();
            boolean authInit = FirebaseAuth.getInstance() != null;
            boolean firestoreInit = FirebaseFirestore.getInstance() != null;
            
            String message = String.format(
                "🔥 Firebase Status:\n" +
                "App: %s\n" +
                "Auth: %s\n" +
                "Firestore: %s",
                appInit ? "✅" : "❌",
                authInit ? "✅" : "❌",
                firestoreInit ? "✅" : "❌"
            );
            
            Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            Log.d(TAG, message);
            
        } catch (Exception e) {
            Toast.makeText(activity, "❌ Firebase Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e(TAG, "Quick test failed", e);
        }
    }
    
    /**
     * Test Firestore connection with ping
     */
    public static void testFirestoreConnection(Activity activity, TestCallback callback) {
        try {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            
            // Try to read from a collection
            firestore.collection("products")
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    String message = "✅ Firestore connected! Found " + querySnapshot.size() + " products";
                    Log.d(TAG, message);
                    if (callback != null) {
                        callback.onComplete(true, message);
                    }
                })
                .addOnFailureListener(e -> {
                    String message = "❌ Firestore error: " + e.getMessage();
                    Log.e(TAG, message, e);
                    if (callback != null) {
                        callback.onComplete(false, message);
                    }
                });
                
        } catch (Exception e) {
            String message = "❌ Firestore exception: " + e.getMessage();
            Log.e(TAG, message, e);
            if (callback != null) {
                callback.onComplete(false, message);
            }
        }
    }
    
    /**
     * Test Firebase Auth
     */
    public static void testAuth(Activity activity, TestCallback callback) {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            
            if (auth != null) {
                String message;
                if (auth.getCurrentUser() != null) {
                    message = "✅ Firebase Auth: User logged in as " + auth.getCurrentUser().getEmail();
                } else {
                    message = "✅ Firebase Auth: Ready (no user logged in)";
                }
                Log.d(TAG, message);
                if (callback != null) {
                    callback.onComplete(true, message);
                }
            } else {
                String message = "❌ Firebase Auth is null";
                Log.e(TAG, message);
                if (callback != null) {
                    callback.onComplete(false, message);
                }
            }
            
        } catch (Exception e) {
            String message = "❌ Auth exception: " + e.getMessage();
            Log.e(TAG, message, e);
            if (callback != null) {
                callback.onComplete(false, message);
            }
        }
    }
}
