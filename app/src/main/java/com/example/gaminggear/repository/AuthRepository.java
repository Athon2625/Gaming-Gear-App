package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.model.User;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    public AuthRepository() {
        if (!USE_MOCK_DATA) {
            try {
                firebaseAuth = FirebaseAuth.getInstance();
                firestore = FirebaseFirestore.getInstance();
                Log.d(TAG, "Firebase initialized successfully");
            } catch (Exception e) {
                Log.e(TAG, "Firebase initialization failed: " + e.getMessage(), e);
                firebaseAuth = null;
                firestore = null;
            }
        }
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        MutableLiveData<FirebaseUser> userData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA || firebaseAuth == null) {
            userData.setValue(null);
        } else {
            userData.setValue(firebaseAuth.getCurrentUser());
        }
        
        return userData;
    }

    public LiveData<String> register(String email, String password, String name) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        Log.d(TAG, "Register attempt - Email: " + email + ", Name: " + name);
        Log.d(TAG, "USE_MOCK_DATA: " + USE_MOCK_DATA + ", USE_FIREBASE: " + AppConfig.USE_FIREBASE);
        
        if (USE_MOCK_DATA || firebaseAuth == null) {
            // Mock mode
            Log.d(TAG, "Using MOCK mode for registration");
            result.setValue("success");
            return result;
        }
        
        Log.d(TAG, "Using FIREBASE mode for registration");
        
        // Firebase Authentication
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    FirebaseUser firebaseUser = task.getResult().getUser();
                    if (firebaseUser != null) {
                        String uid = firebaseUser.getUid();
                        Log.d(TAG, "✅ Firebase Auth user created - UID: " + uid);
                        
                        // Create user document in Firestore
                        User user = new User(uid, name, email);
                        createUserDocument(user, result);
                    } else {
                        Log.e(TAG, "❌ Firebase user is null after registration");
                        result.setValue("error: Registration failed");
                    }
                } else {
                    String errorMsg = task.getException() != null ? 
                        task.getException().getMessage() : "Registration failed";
                    Log.e(TAG, "❌ Firebase Auth registration failed: " + errorMsg);
                    result.setValue("error: " + errorMsg);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Firebase Auth exception: " + e.getMessage(), e);
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    private void createUserDocument(User user, MutableLiveData<String> result) {
        if (firestore == null) {
            Log.e(TAG, "❌ Firestore is null! Cannot create user document");
            result.setValue("error: Firestore not initialized");
            return;
        }
        
        Log.d(TAG, "Creating user document in Firestore...");
        Log.d(TAG, "  - UID: " + user.getUid());
        Log.d(TAG, "  - Name: " + user.getName());
        Log.d(TAG, "  - Email: " + user.getEmail());
        
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", user.getUid());
        userData.put("name", user.getName());
        userData.put("email", user.getEmail());
        userData.put("phone", user.getPhone() != null ? user.getPhone() : "");
        userData.put("avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "");
        userData.put("createdAt", System.currentTimeMillis());
        
        String collectionPath = Constants.COLLECTION_USERS;
        Log.d(TAG, "  - Collection: " + collectionPath);
        Log.d(TAG, "  - Document ID: " + user.getUid());
        
        firestore.collection(collectionPath)
            .document(user.getUid())
            .set(userData)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "✅ User document created successfully in Firestore!");
                Log.d(TAG, "  - Collection: " + collectionPath + "/" + user.getUid());
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Error creating user document in Firestore: " + e.getMessage(), e);
                Log.e(TAG, "  - Collection: " + collectionPath);
                Log.e(TAG, "  - Document ID: " + user.getUid());
                result.setValue("error: Failed to save user data - " + e.getMessage());
            });
    }

    public LiveData<String> login(String email, String password) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        Log.d(TAG, "Login attempt - Email: " + email + ", USE_MOCK_DATA: " + USE_MOCK_DATA + ", USE_FIREBASE: " + AppConfig.USE_FIREBASE);
        
        if (USE_MOCK_DATA || firebaseAuth == null) {
            // Mock mode - always success
            Log.d(TAG, "Using MOCK mode for login");
            result.setValue("success");
            return result;
        }
        
        Log.d(TAG, "Using FIREBASE mode for login");
        
        // Firebase Authentication
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d(TAG, "✅ Firebase login successful for: " + email);
                    result.setValue("success");
                } else {
                    String errorMsg = task.getException() != null ? 
                        task.getException().getMessage() : "Login failed";
                    Log.e(TAG, "❌ Firebase login failed: " + errorMsg);
                    result.setValue("error: " + errorMsg);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Firebase login exception: " + e.getMessage(), e);
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public void logout() {
        if (!USE_MOCK_DATA && firebaseAuth != null) {
            firebaseAuth.signOut();
            Log.d(TAG, "User logged out");
        }
    }

    public LiveData<User> getUserData(String userId) {
        MutableLiveData<User> userData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA || firestore == null) {
            userData.setValue(null);
            return userData;
        }
        
        firestore.collection(Constants.COLLECTION_USERS)
            .document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    User user = documentSnapshot.toObject(User.class);
                    userData.setValue(user);
                } else {
                    userData.setValue(null);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting user data: " + e.getMessage());
                userData.setValue(null);
            });
        
        return userData;
    }

    public LiveData<String> updateUserProfile(User user) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA || firestore == null) {
            result.setValue("success");
            return result;
        }
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", user.getName());
        updates.put("phone", user.getPhone());
        updates.put("avatarUrl", user.getAvatarUrl());
        
        firestore.collection(Constants.COLLECTION_USERS)
            .document(user.getUid())
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "User profile updated");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error updating profile: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }
    
    public String getCurrentUserId() {
        if (USE_MOCK_DATA || firebaseAuth == null) {
            return null;
        }
        FirebaseUser user = firebaseAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }
}
