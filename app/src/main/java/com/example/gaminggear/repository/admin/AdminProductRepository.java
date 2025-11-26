package com.example.gaminggear.repository.admin;

import com.example.gaminggear.model.Product;
import com.example.gaminggear.model.admin.ProductVariant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AdminProductRepository {
    private static AdminProductRepository instance;
    private static final Map<String, Product> products = new HashMap<>();
    private static final Map<String, List<ProductVariant>> productVariants = new HashMap<>();
    
    public static AdminProductRepository getInstance() {
        if (instance == null) {
            instance = new AdminProductRepository();
            initMockData();
        }
        return instance;
    }

    private static void initMockData() {
        if (!products.isEmpty()) return;
        
        // Import existing products from MockDataSource
        List<Product> existingProducts = com.example.gaminggear.data.MockDataSource.getInstance().getAllProducts();
        for (Product p : existingProducts) {
            products.put(p.getProductId(), p);
            
            // Add variants for each product
            List<ProductVariant> variants = new ArrayList<>();
            variants.add(new ProductVariant("var_" + p.getProductId() + "_1", p.getProductId(), 
                "Black", "#000000", "Standard", 50, 0, p.getProductId() + "-BLK"));
            variants.add(new ProductVariant("var_" + p.getProductId() + "_2", p.getProductId(), 
                "White", "#FFFFFF", "Standard", 30, 0, p.getProductId() + "-WHT"));
            productVariants.put(p.getProductId(), variants);
        }
    }

    // CRUD Operations
    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public Product getProductById(String productId) {
        return products.get(productId);
    }

    public String createProduct(Product product) {
        String productId = "prod_" + UUID.randomUUID().toString().substring(0, 8);
        product.setProductId(productId);
        products.put(productId, product);
        productVariants.put(productId, new ArrayList<>());
        return productId;
    }

    public boolean updateProduct(Product product) {
        if (products.containsKey(product.getProductId())) {
            products.put(product.getProductId(), product);
            return true;
        }
        return false;
    }

    public boolean deleteProduct(String productId) {
        if (products.containsKey(productId)) {
            products.remove(productId);
            productVariants.remove(productId);
            return true;
        }
        return false;
    }

    public boolean toggleProductVisibility(String productId) {
        Product product = products.get(productId);
        if (product != null) {
            boolean newVisibility = !product.isAvailable();
            product.setAvailable(newVisibility);
            return true;
        }
        return false;
    }

    // Variant Operations
    public List<ProductVariant> getProductVariants(String productId) {
        return productVariants.getOrDefault(productId, new ArrayList<>());
    }

    public String addVariant(ProductVariant variant) {
        String variantId = "var_" + UUID.randomUUID().toString().substring(0, 8);
        variant.setVariantId(variantId);
        
        List<ProductVariant> variants = productVariants.getOrDefault(variant.getProductId(), new ArrayList<>());
        variants.add(variant);
        productVariants.put(variant.getProductId(), variants);
        return variantId;
    }

    public boolean updateVariant(ProductVariant variant) {
        List<ProductVariant> variants = productVariants.get(variant.getProductId());
        if (variants != null) {
            for (int i = 0; i < variants.size(); i++) {
                if (variants.get(i).getVariantId().equals(variant.getVariantId())) {
                    variants.set(i, variant);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean deleteVariant(String productId, String variantId) {
        List<ProductVariant> variants = productVariants.get(productId);
        if (variants != null) {
            return variants.removeIf(v -> v.getVariantId().equals(variantId));
        }
        return false;
    }

    public int getTotalStock(String productId) {
        List<ProductVariant> variants = productVariants.get(productId);
        if (variants == null) return 0;
        return variants.stream().mapToInt(ProductVariant::getStockQuantity).sum();
    }

    public List<Product> searchProducts(String query) {
        List<Product> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Product product : products.values()) {
            if (product.getName().toLowerCase().contains(lowerQuery) || 
                product.getCategory().toLowerCase().contains(lowerQuery)) {
                results.add(product);
            }
        }
        return results;
    }
}
