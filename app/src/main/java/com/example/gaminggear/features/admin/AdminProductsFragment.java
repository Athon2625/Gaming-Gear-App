package com.example.gaminggear.features.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gaminggear.R;
import com.example.gaminggear.adapter.admin.AdminProductAdapter;
import com.example.gaminggear.databinding.FragmentAdminProductsBinding;
import com.example.gaminggear.model.Product;
import com.example.gaminggear.repository.admin.AdminProductRepository;
import com.example.gaminggear.utils.AuthManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class AdminProductsFragment extends Fragment {

    private FragmentAdminProductsBinding binding;
    private AdminProductAdapter productAdapter;
    private AdminProductRepository productRepository;
    private List<Product> allProducts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        productRepository = AdminProductRepository.getInstance();
        allProducts = new ArrayList<>();

        setupRecyclerView();
        setupSearch();
        setupButtons();
        loadProducts();
    }

    private void setupRecyclerView() {
        productAdapter = new AdminProductAdapter(requireContext(), new AdminProductAdapter.OnAdminProductActionListener() {
            @Override
            public void onEditProduct(Product product) {
                showEditProductDialog(product);
            }

            @Override
            public void onDeleteProduct(Product product) {
                showDeleteConfirmDialog(product);
            }

            @Override
            public void onToggleVisibility(Product product) {
                toggleProductVisibility(product);
            }

            @Override
            public void onManageVariants(Product product) {
                showManageVariantsDialog(product);
            }

            @Override
            public void onManageInventory(Product product) {
                showManageInventoryDialog(product);
            }
        });
        
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(productAdapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterProducts(String query) {
        if (query.trim().isEmpty()) {
            productAdapter.setProducts(allProducts);
            binding.tvProductCount.setText("Total: " + allProducts.size() + " products");
        } else {
            List<Product> filtered = productRepository.searchProducts(query);
            productAdapter.setProducts(filtered);
            binding.tvProductCount.setText("Found: " + filtered.size() + " products");
        }
    }

    private void setupButtons() {
        binding.fabAddProduct.setOnClickListener(v -> showAddProductDialog());
    }

    private void loadProducts() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        allProducts = productRepository.getAllProducts();
        
        binding.progressBar.setVisibility(View.GONE);
        
        if (allProducts != null && !allProducts.isEmpty()) {
            productAdapter.setProducts(allProducts);
            binding.tvProductCount.setText("Total: " + allProducts.size() + " products");
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvProducts.setVisibility(View.VISIBLE);
        } else {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvProducts.setVisibility(View.GONE);
        }
    }

    private void showAddProductDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        
        TextInputEditText etName = dialogView.findViewById(R.id.etProductName);
        TextInputEditText etCategory = dialogView.findViewById(R.id.etProductCategory);
        TextInputEditText etPrice = dialogView.findViewById(R.id.etProductPrice);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etProductDescription);
        TextInputEditText etImageUrl = dialogView.findViewById(R.id.etProductImageUrl);

        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Add New Product")
            .setView(dialogView)
            .setPositiveButton("Add", (dialog, which) -> {
                String name = etName.getText().toString().trim();
                String category = etCategory.getText().toString().trim();
                String priceStr = etPrice.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                String imageUrl = etImageUrl.getText().toString().trim();

                if (name.isEmpty() || category.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Please fill required fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                double price = Double.parseDouble(priceStr);
                Product product = new Product();
                product.setName(name);
                product.setCategory(category);
                product.setPrice(price);
                product.setDescription(description);
                product.setAvailable(true);
                
                List<String> images = new ArrayList<>();
                if (!imageUrl.isEmpty()) {
                    images.add(imageUrl);
                }
                product.setImageUrls(images);

                String productId = productRepository.createProduct(product);
                if (productId != null) {
                    Toast.makeText(requireContext(), "Product added successfully", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(requireContext(), "Failed to add product", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showEditProductDialog(Product product) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        
        TextInputEditText etName = dialogView.findViewById(R.id.etProductName);
        TextInputEditText etCategory = dialogView.findViewById(R.id.etProductCategory);
        TextInputEditText etPrice = dialogView.findViewById(R.id.etProductPrice);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etProductDescription);
        TextInputEditText etImageUrl = dialogView.findViewById(R.id.etProductImageUrl);

        // Pre-fill with existing data
        etName.setText(product.getName());
        etCategory.setText(product.getCategory());
        etPrice.setText(String.valueOf(product.getPrice()));
        etDescription.setText(product.getDescription());
        if (product.getImageUrls() != null && !product.getImageUrls().isEmpty()) {
            etImageUrl.setText(product.getImageUrls().get(0));
        }

        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Edit Product")
            .setView(dialogView)
            .setPositiveButton("Save", (dialog, which) -> {
                product.setName(etName.getText().toString().trim());
                product.setCategory(etCategory.getText().toString().trim());
                product.setPrice(Double.parseDouble(etPrice.getText().toString().trim()));
                product.setDescription(etDescription.getText().toString().trim());
                
                String imageUrl = etImageUrl.getText().toString().trim();
                List<String> images = new ArrayList<>();
                if (!imageUrl.isEmpty()) {
                    images.add(imageUrl);
                }
                product.setImageUrls(images);

                if (productRepository.updateProduct(product)) {
                    Toast.makeText(requireContext(), "Product updated", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(requireContext(), "Failed to update", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showDeleteConfirmDialog(Product product) {
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete \"" + product.getName() + "\"?")
            .setPositiveButton("Delete", (dialog, which) -> {
                if (productRepository.deleteProduct(product.getProductId())) {
                    Toast.makeText(requireContext(), "Product deleted", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void toggleProductVisibility(Product product) {
        if (productRepository.toggleProductVisibility(product.getProductId())) {
            String status = product.isAvailable() ? "hidden" : "visible";
            Toast.makeText(requireContext(), "Product is now " + status, Toast.LENGTH_SHORT).show();
            loadProducts();
        }
    }

    private void showManageVariantsDialog(Product product) {
        Toast.makeText(requireContext(), "Variant management coming soon", Toast.LENGTH_SHORT).show();
    }

    private void showManageInventoryDialog(Product product) {
        Toast.makeText(requireContext(), "Inventory management coming soon", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
