package com.example.gaminggear.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.gaminggear.model.Product;
import com.example.gaminggear.model.Review;
import com.example.gaminggear.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductViewModel extends ViewModel {
    private ProductRepository productRepository;
    private MutableLiveData<List<Product>> filteredProducts;

    public ProductViewModel() {
        productRepository = new ProductRepository();
        filteredProducts = new MutableLiveData<>(new ArrayList<>());
    }

    public LiveData<List<Product>> getAllProducts() {
        return productRepository.getAllProducts();
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        return productRepository.getProductsByCategory(category);
    }

    public LiveData<Product> getProductById(String productId) {
        return productRepository.getProductById(productId);
    }

    public LiveData<List<Product>> searchProducts(String query) {
        return productRepository.searchProducts(query);
    }

    public LiveData<List<Product>> getFeaturedProducts() {
        return productRepository.getFeaturedProducts();
    }

    public LiveData<List<Review>> getProductReviews(String productId) {
        return productRepository.getProductReviews(productId);
    }

    public LiveData<String> addReview(Review review) {
        return productRepository.addReview(review);
    }

    public void filterProducts(List<Product> products, String category, String brand, double minPrice, double maxPrice, double minRating, boolean inStockOnly, String sort) {
        List<Product> filtered = new ArrayList<>(products);

        // Filter by category
        if (category != null && !category.isEmpty() && !category.equals("All") && !category.equals("All Categories")) {
            filtered = filtered.stream()
                    .filter(p -> p.getCategory() != null && p.getCategory().equals(category))
                    .collect(Collectors.toList());
        }

        // Filter by brand
        if (brand != null && !brand.isEmpty()) {
            filtered = filtered.stream()
                    .filter(p -> p.getBrand() != null && p.getBrand().equals(brand))
                    .collect(Collectors.toList());
        }

        // Filter by price range
        if (minPrice > 0 || maxPrice < Double.MAX_VALUE) {
            filtered = filtered.stream()
                    .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                    .collect(Collectors.toList());
        }

        // Filter by rating
        if (minRating > 0) {
            filtered = filtered.stream()
                    .filter(p -> p.getRating() >= minRating)
                    .collect(Collectors.toList());
        }

        // Filter by stock availability
        if (inStockOnly) {
            filtered = filtered.stream()
                    .filter(p -> p.getStock() > 0)
                    .collect(Collectors.toList());
        }

        // Sorting
        if (sort != null) {
            switch (sort) {
                case "Price: Low to High":
                    filtered.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                    break;
                case "Price: High to Low":
                    filtered.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                    break;
                case "Rating: High to Low":
                    filtered.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                    break;
                case "Name: A to Z":
                    filtered.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                    break;
                case "Name: Z to A":
                    filtered.sort((a, b) -> b.getName().compareToIgnoreCase(a.getName()));
                    break;
                case "Newest First":
                case "Newest":
                    filtered.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    break;
                default:
                    // Relevance / default keep original order
            }
        }

        filteredProducts.setValue(filtered);
    }

    public LiveData<List<Product>> getFilteredProducts() {
        return filteredProducts;
    }
}
