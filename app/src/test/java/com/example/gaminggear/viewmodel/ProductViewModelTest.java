package com.example.gaminggear.viewmodel;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.gaminggear.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductViewModelTest {

    @Test
    public void filterByBrandAndPrice_andSortByPriceAsc() {
        ProductViewModel vm = new ProductViewModel();
        List<Product> products = new ArrayList<>();

        Product p1 = new Product("p1", "A", 1000, "Mouse", "url");
        p1.setBrand("Logitech");
        p1.setRating(4.5);

        Product p2 = new Product("p2", "B", 2000, "Mouse", "url");
        p2.setBrand("Logitech");
        p2.setRating(4.0);

        Product p3 = new Product("p3", "C", 1500, "Mouse", "url");
        p3.setBrand("Razer");
        p3.setRating(4.8);

        products.add(p1);
        products.add(p2);
        products.add(p3);

        vm.filterProducts(products, "Mouse", "Logitech", 0, Double.MAX_VALUE, "Price: Low to High");
        List<Product> filtered = vm.getFilteredProducts().getValue();
        assertNotNull(filtered);
        assertEquals(2, filtered.size());
        assertEquals("p1", filtered.get(0).getId());
        assertEquals("p2", filtered.get(1).getId());
    }

    @Test
    public void filterByCategoryAndRatingSort() {
        ProductViewModel vm = new ProductViewModel();
        List<Product> products = new ArrayList<>();

        Product p1 = new Product("p1", "A", 1000, "Keyboard", "url");
        p1.setBrand("Logitech");
        p1.setRating(4.5);

        Product p2 = new Product("p2", "B", 2000, "Keyboard", "url");
        p2.setBrand("Razer");
        p2.setRating(4.9);

        products.add(p1);
        products.add(p2);

        vm.filterProducts(products, "Keyboard", "All", 0, Double.MAX_VALUE, "Rating: High to Low");
        List<Product> filtered = vm.getFilteredProducts().getValue();
        assertNotNull(filtered);
        assertEquals(2, filtered.size());
        assertEquals("p2", filtered.get(0).getId());
        assertEquals("p1", filtered.get(1).getId());
    }
}

