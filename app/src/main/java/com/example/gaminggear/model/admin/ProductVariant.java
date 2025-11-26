package com.example.gaminggear.model.admin;

public class ProductVariant {
    private String variantId;
    private String productId;
    private String colorName;
    private String colorHex;
    private String size;
    private int stockQuantity;
    private double priceAdjustment; // +/- from base price
    private String sku;
    private boolean isAvailable;

    public ProductVariant() {
    }

    public ProductVariant(String variantId, String productId, String colorName, String colorHex, 
                         String size, int stockQuantity, double priceAdjustment, String sku) {
        this.variantId = variantId;
        this.productId = productId;
        this.colorName = colorName;
        this.colorHex = colorHex;
        this.size = size;
        this.stockQuantity = stockQuantity;
        this.priceAdjustment = priceAdjustment;
        this.sku = sku;
        this.isAvailable = stockQuantity > 0;
    }

    // Getters and Setters
    public String getVariantId() { return variantId; }
    public void setVariantId(String variantId) { this.variantId = variantId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getColorName() { return colorName; }
    public void setColorName(String colorName) { this.colorName = colorName; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { 
        this.stockQuantity = stockQuantity;
        this.isAvailable = stockQuantity > 0;
    }

    public double getPriceAdjustment() { return priceAdjustment; }
    public void setPriceAdjustment(double priceAdjustment) { this.priceAdjustment = priceAdjustment; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}
