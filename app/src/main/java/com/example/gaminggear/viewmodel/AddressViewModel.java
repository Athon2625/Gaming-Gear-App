package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.Address;
import com.example.gaminggear.repository.AddressRepository;

import java.util.List;

public class AddressViewModel extends ViewModel {
    private AddressRepository addressRepository;

    public AddressViewModel() {
        addressRepository = new AddressRepository();
    }

    public LiveData<List<Address>> getUserAddresses(String userId) {
        return addressRepository.getUserAddresses(userId);
    }

    public LiveData<String> addAddress(String userId, Address address) {
        return addressRepository.addAddress(userId, address);
    }

    public LiveData<String> updateAddress(String userId, Address address) {
        return addressRepository.updateAddress(userId, address);
    }

    public LiveData<String> deleteAddress(String userId, String addressId) {
        return addressRepository.deleteAddress(userId, addressId);
    }

    public LiveData<Address> getDefaultAddress(String userId) {
        return addressRepository.getDefaultAddress(userId);
    }
}
