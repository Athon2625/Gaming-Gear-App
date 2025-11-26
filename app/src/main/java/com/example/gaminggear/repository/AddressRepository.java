package com.example.gaminggear.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.gaminggear.model.Address;
import com.example.gaminggear.utils.AppConfig;
import com.example.gaminggear.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AddressRepository {
    private static final String TAG = "AddressRepository";
    private static final boolean USE_MOCK_DATA = !AppConfig.USE_FIREBASE; // Use AppConfig
    
    private FirebaseFirestore firestore;
    private static List<Address> mockAddresses = new ArrayList<>(); // Mock storage

    public AddressRepository() {
        if (!USE_MOCK_DATA) {
            try {
                firestore = FirebaseFirestore.getInstance();
                Log.d(TAG, "Firestore initialized");
            } catch (Exception e) {
                Log.e(TAG, "Firestore init failed: " + e.getMessage());
                firestore = null;
            }
        }
    }

    public LiveData<List<Address>> getUserAddresses(String userId) {
        MutableLiveData<List<Address>> addressData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Filter addresses by userId
            List<Address> userAddresses = new ArrayList<>();
            for (Address addr : mockAddresses) {
                if (addr.getUserId().equals(userId)) {
                    userAddresses.add(addr);
                }
            }
            Log.d(TAG, "Mock: Loaded " + userAddresses.size() + " addresses for user " + userId);
            addressData.setValue(userAddresses);
            return addressData;
        }
        
        if (firestore == null) {
            addressData.setValue(new ArrayList<>());
            return addressData;
        }
        
        firestore.collection(Constants.COLLECTION_ADDRESSES)
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Address> addresses = new ArrayList<>();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Address address = document.toObject(Address.class);
                    addresses.add(address);
                }
                Log.d(TAG, "Loaded " + addresses.size() + " addresses for user " + userId);
                addressData.setValue(addresses);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading addresses: " + e.getMessage());
                addressData.setValue(new ArrayList<>());
            });
        
        return addressData;
    }

    public LiveData<String> addAddress(String userId, Address address) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Generate ID for mock address
            String addressId = "addr_" + System.currentTimeMillis();
            address.setId(addressId);
            address.setUserId(userId);
            
            // If this is set as default, unset all other default addresses for this user
            if (address.isDefault()) {
                for (Address addr : mockAddresses) {
                    if (addr.getUserId().equals(userId)) {
                        addr.setDefault(false);
                    }
                }
            }
            
            // Add to mock storage
            mockAddresses.add(address);
            Log.d(TAG, "Mock: Address added successfully. Total addresses: " + mockAddresses.size());
            result.setValue("success");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        String addressId = firestore.collection(Constants.COLLECTION_ADDRESSES).document().getId();
        address.setId(addressId);
        address.setUserId(userId);
        
        firestore.collection(Constants.COLLECTION_ADDRESSES)
            .document(addressId)
            .set(address)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Address added successfully");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error adding address: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public LiveData<String> updateAddress(String userId, Address address) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Find and update existing address
            boolean found = false;
            for (int i = 0; i < mockAddresses.size(); i++) {
                if (mockAddresses.get(i).getId().equals(address.getId())) {
                    // If this is set as default, unset all other default addresses for this user
                    if (address.isDefault()) {
                        for (Address addr : mockAddresses) {
                            if (addr.getUserId().equals(userId) && !addr.getId().equals(address.getId())) {
                                addr.setDefault(false);
                            }
                        }
                    }
                    mockAddresses.set(i, address);
                    found = true;
                    Log.d(TAG, "Mock: Address updated successfully");
                    break;
                }
            }
            result.setValue(found ? "success" : "error: Address not found");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_ADDRESSES)
            .document(address.getId())
            .set(address)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Address updated successfully");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error updating address: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public LiveData<String> deleteAddress(String userId, String addressId) {
        MutableLiveData<String> result = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Remove address from mock storage
            boolean removed = mockAddresses.removeIf(addr -> addr.getId().equals(addressId));
            Log.d(TAG, "Mock: Address deleted. Success: " + removed);
            result.setValue(removed ? "success" : "error: Address not found");
            return result;
        }
        
        if (firestore == null) {
            result.setValue("error: Firebase not configured");
            return result;
        }
        
        firestore.collection(Constants.COLLECTION_ADDRESSES)
            .document(addressId)
            .delete()
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Address deleted successfully");
                result.setValue("success");
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error deleting address: " + e.getMessage());
                result.setValue("error: " + e.getMessage());
            });
        
        return result;
    }

    public LiveData<Address> getDefaultAddress(String userId) {
        MutableLiveData<Address> addressData = new MutableLiveData<>();
        
        if (USE_MOCK_DATA) {
            // Find default address for this user
            for (Address addr : mockAddresses) {
                if (addr.getUserId().equals(userId) && addr.isDefault()) {
                    Log.d(TAG, "Mock: Found default address for user " + userId);
                    addressData.setValue(addr);
                    return addressData;
                }
            }
            Log.d(TAG, "Mock: No default address found for user " + userId);
            addressData.setValue(null);
            return addressData;
        }
        
        if (firestore == null) {
            addressData.setValue(null);
            return addressData;
        }
        
        firestore.collection(Constants.COLLECTION_ADDRESSES)
            .whereEqualTo("userId", userId)
            .whereEqualTo("isDefault", true)
            .limit(1)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    addressData.setValue(queryDocumentSnapshots.getDocuments().get(0).toObject(Address.class));
                } else {
                    addressData.setValue(null);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading default address: " + e.getMessage());
                addressData.setValue(null);
            });
        
        return addressData;
    }
}
