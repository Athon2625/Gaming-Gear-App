package com.example.gaminggear.features.address;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.gaminggear.adapter.AddressAdapter;
import com.example.gaminggear.databinding.ActivityAddressListBinding;
import com.example.gaminggear.model.Address;
import com.example.gaminggear.utils.Constants;
import com.example.gaminggear.utils.SharedPrefsManager;
import com.example.gaminggear.viewmodel.AddressViewModel;
// Firebase imports commented out - using mock data
// import com.google.firebase.auth.FirebaseAuth;

public class AddressListActivity extends AppCompatActivity {

    private ActivityAddressListBinding binding;
    private AddressViewModel addressViewModel;
    private AddressAdapter addressAdapter;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        addressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        
        userId = SharedPrefsManager.getInstance(this).getUserId();
        // Firebase auth disabled - using mock data
        // if (userId == null && FirebaseAuth.getInstance().getCurrentUser() != null) {
        //     userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        // }

        setupToolbar();
        setupRecyclerView();
        setupButtons();
        loadAddresses();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("My Addresses");
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        addressAdapter = new AddressAdapter(this, new AddressAdapter.OnAddressListener() {
            @Override
            public void onAddressSelect(Address address) {
                setDefaultAddress(address);
            }

            @Override
            public void onAddressEdit(Address address) {
                Intent intent = new Intent(AddressListActivity.this, AddAddressActivity.class);
                intent.putExtra(Constants.EXTRA_ADDRESS_ID, address.getId());
                startActivity(intent);
            }

            @Override
            public void onAddressDelete(Address address) {
                showDeleteConfirmation(address);
            }
        });
        
        binding.rvAddresses.setAdapter(addressAdapter);
    }

    private void setupButtons() {
        binding.fabAddAddress.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddAddressActivity.class);
            startActivity(intent);
        });
    }

    private void loadAddresses() {
        if (userId == null) return;

        addressViewModel.getUserAddresses(userId).observe(this, addresses -> {
            if (addresses != null) {
                addressAdapter.setAddresses(addresses);
            }
        });
    }

    private void setDefaultAddress(Address address) {
        address.setDefault(true);
        addressViewModel.updateAddress(address.getUserId(), address).observe(this, result -> {
            if (result.equals("success")) {
                Toast.makeText(this, "Default address updated", Toast.LENGTH_SHORT).show();
                loadAddresses();
            } else {
                Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmation(Address address) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Address")
            .setMessage("Are you sure you want to delete this address?")
            .setPositiveButton("Delete", (dialog, which) -> {
                addressViewModel.deleteAddress(address.getUserId(), address.getId()).observe(this, result -> {
                    if (result.equals("success")) {
                        Toast.makeText(this, "Address deleted", Toast.LENGTH_SHORT).show();
                        loadAddresses();
                    } else {
                        Toast.makeText(this, result.replace("error: ", ""), Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAddresses();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
