package com.example.gaminggear;

import android.app.Application;
import android.util.Log;

import com.example.gaminggear.utils.AppContextProvider;
import com.example.gaminggear.utils.AppConfig;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class GamingGearApp extends Application {
    
    private static final String TAG = "GamingGearApp";
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        Log.d(TAG, "🚀 Gaming Gear App starting...");
        
        // Set app context for global access
        AppContextProvider.setContext(this);
        
        // Initialize Firebase if enabled
        if (AppConfig.USE_FIREBASE) {
            initializeFirebase();
        } else {
            Log.d(TAG, "🧪 Running in MOCK DATA mode - Firebase disabled");
        }
        
        Log.d(TAG, "✅ App initialized - Mode: " + AppConfig.getMode());
    }
    
    private void initializeFirebase() {
        try {
            // Initialize Firebase App
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "🔥 Firebase App initialized");
            } else {
                Log.d(TAG, "🔥 Firebase App already initialized");
            }
            
            // Initialize Firebase Auth
            FirebaseAuth auth = FirebaseAuth.getInstance();
            if (auth != null) {
                Log.d(TAG, "✅ Firebase Auth ready");
                
                // Log current user if exists
                if (auth.getCurrentUser() != null) {
                    Log.d(TAG, "👤 Current user: " + auth.getCurrentUser().getEmail());
                } else {
                    Log.d(TAG, "👤 No user logged in");
                }
            }
            
            // Initialize Firestore with settings
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            if (firestore != null) {
                // Enable offline persistence
                FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                    .build();
                firestore.setFirestoreSettings(settings);
                
                Log.d(TAG, "✅ Firestore ready with offline persistence");
            }
            
            Log.d(TAG, "🎉 Firebase initialization complete!");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ Firebase initialization failed: " + e.getMessage(), e);
            Log.e(TAG, "⚠️ App will run in MOCK DATA mode");
        }
    }
}
