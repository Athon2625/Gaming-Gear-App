package com.example.gaminggear.features.address;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.databinding.ActivityAddAddressBinding;
import com.example.gaminggear.model.Address;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.AddressViewModel;
// Firebase imports commented out - using mock data
// import com.google.firebase.auth.FirebaseAuth;

public class AddAddressActivity extends AppCompatActivity {

    private ActivityAddAddressBinding binding;
    private AddressViewModel addressViewModel;
    private String userId;
    private String addressId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        addressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        
        userId = SharedPrefsManager.getInstance(this).getUserId();
        // Firebase auth disabled - using mock data
        // if (userId == null && FirebaseAuth.getInstance().getCurrentUser() != null) {
        //     userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        // }

        addressId = getIntent().getStringExtra(Constants.EXTRA_ADDRESS_ID);
        isEditMode = addressId != null;

        setupToolbar();
        setupButtons();
        
        if (isEditMode) {
            loadAddressData();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(isEditMode ? "Edit Address" : "Add Address");
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupButtons() {
        binding.btnSaveAddress.setOnClickListener(v -> saveAddress());
    }

    private void loadAddressData() {
        // TODO: Load address data for editing
    }

    private void saveAddress() {
        String fullName = binding.etFullName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String addressLine = binding.etAddressLine.getText().toString().trim();
        String city = binding.etCity.getText().toString().trim();
        String district = binding.etDistrict.getText().toString().trim();
        String ward = binding.etWard.getText().toString().trim();
        boolean isDefault = binding.cbSetDefault.isChecked();

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError("Full name is required");
            return;
        }
        binding.tilFullName.setError(null);

        if (TextUtils.isEmpty(phone)) {
            binding.tilPhone.setError("Phone is required");
            return;
        }
        binding.tilPhone.setError(null);

        if (TextUtils.isEmpty(addressLine)) {
            binding.tilAddressLine.setError("Address is required");
            return;
        }
        binding.tilAddressLine.setError(null);

        if (TextUtils.isEmpty(city)) {
            binding.tilCity.setError("City is required");
            return;
        }
        binding.tilCity.setError(null);

        if (TextUtils.isEmpty(district)) {
            binding.tilDistrict.setError("District is required");
            return;
        }
        binding.tilDistrict.setError(null);

        if (TextUtils.isEmpty(ward)) {
            binding.tilWard.setError("Ward is required");
            return;
        }
        binding.tilWard.setError(null);

        binding.btnSaveAddress.setEnabled(false);
        binding.btnSaveAddress.setText("Saving...");

        Address address = new Address();
        address.setUserId(userId);
        address.setFullName(fullName);
        address.setPhone(phone);
        address.setAddressLine(addressLine);
        address.setCity(city);
        address.setDistrict(district);
        address.setWard(ward);
        address.setDefault(isDefault);

        if (isEditMode) {
            address.setId(addressId);
            addressViewModel.updateAddress(userId, address)
                .observe(this, result -> handleResult(result, "Address updated"));
        } else {
            addressViewModel.addAddress(userId, address)
                .observe(this, result -> handleResult(result, "Address added"));
        }
    }

    private void handleResult(String result, String successMessage) {
        binding.btnSaveAddress.setEnabled(true);
        binding.btnSaveAddress.setText("Save Address");

        if (result.equals("success")) {
            Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
