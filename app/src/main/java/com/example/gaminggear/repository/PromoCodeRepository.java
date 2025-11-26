package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.model.PromoCode;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class PromoCodeRepository {
    private static final String TAG = "PromoCodeRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private FirebaseFirestore firestore;
    private List<PromoCode> mockPromoCodes;

    public PromoCodeRepository() {
        if (!USE_MOCK_DATA) {
            try {
                firestore = FirebaseFirestore.getInstance();
            } catch (Exception e) {
                Log.e(TAG, "Firestore init failed: " + e.getMessage());
                firestore = null;
            }
        }
        
        // Initialize mock promo codes
        initMockPromoCodes();
    }

    private void initMockPromoCodes() {
        mockPromoCodes = new ArrayList<>();
        
        // Add some mock promo codes
        long oneMonth = 30L * 24 * 60 * 60 * 1000;
        
        PromoCode promo1 = new PromoCode("GAMING10", 10, 100000, 500000, System.currentTimeMillis() + oneMonth);
        promo1.setId("promo1");
        mockPromoCodes.add(promo1);
        
        PromoCode promo2 = new PromoCode("GEAR20", 20, 200000, 1000000, System.currentTimeMillis() + oneMonth);
        promo2.setId("promo2");
        mockPromoCodes.add(promo2);
        
        PromoCode promo3 = new PromoCode("NEWUSER15", 15, 150000, 300000, System.currentTimeMillis() + oneMonth);
        promo3.setId("promo3");
        mockPromoCodes.add(promo3);
    }

    public LiveData<PromoCode> validatePromoCode(String code, double orderTotal) {
        MutableLiveData<PromoCode> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Search in mock data
            for (PromoCode promo : mockPromoCodes) {
                if (promo.getCode().equalsIgnoreCase(code)) {
                    if (promo.isValid() && orderTotal >= promo.getMinOrderValue()) {
                        result.setValue(promo);
                    } else {
                        result.setValue(null);
                    }
                    return result;
                }
            }
            result.setValue(null);
            return result;
        }
        
        if (firestore == null) {
            result.setValue(null);
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_PROMO_CODES)
            .whereEqualTo("code", code.toUpperCase())
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    PromoCode promo = queryDocumentSnapshots.getDocuments().get(0).toObject(PromoCode.class);
                    if (promo != null && promo.isValid() && orderTotal >= promo.getMinOrderValue()) {
                        result.setValue(promo);
                    } else {
                        result.setValue(null);
                    }
                } else {
                    result.setValue(null);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error validating promo: " + e.getMessage());
                result.setValue(null);
            });
        
        return result;
    }

    public LiveData<List<PromoCode>> getAllPromoCodes() {
        MutableLiveData<List<PromoCode>> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            result.setValue(mockPromoCodes);
            return result;
        }
        
        if (firestore == null) {
            result.setValue(new ArrayList<>());
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_PROMO_CODES)
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<PromoCode> promos = queryDocumentSnapshots.toObjects(PromoCode.class);
                result.setValue(promos);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading promos: " + e.getMessage());
                result.setValue(new ArrayList<>());
            });
        
        return result;
    }
}
