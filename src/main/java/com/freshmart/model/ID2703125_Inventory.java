package com.freshmart.model;

import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ID2703125_Inventory {

    // Store products using Product ID as the key
    private final Map<String, ID2703125_Product> products;

    // Constructor
    public ID2703125_Inventory() {
        products = new LinkedHashMap<>();
    }

    // Add a new product
    public void addProduct(ID2703125_Product product) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        String productId = product.getProductId();

        if (products.containsKey(productId)) {
            throw new IllegalArgumentException(
                    "Product ID already exists: " + productId
            );
        }

        products.put(productId, product);
    }

    // Find product by ID
    public ID2703125_Product getProductById(String productId) {

        if (productId == null || productId.isBlank()) {
            return null;
        }

        return products.get(productId);
    }

    // Update existing product
    public boolean updateProduct(
            String productId,
            String productName,
            ID2703125_ProductCategory category,
            BigDecimal unitPrice) {

        ID2703125_Product product = getProductById(productId);

        if (product == null) {
            return false;
        }

        product.updateProduct(productName, category, unitPrice);

        return true;
    }

    // Remove product
    public boolean removeProduct(String productId) {

        if (productId == null || productId.isBlank()) {
            return false;
        }

        return products.remove(productId) != null;
    }

    // Update stock quantity
    public boolean updateStockQuantity(
            String productId,
            int quantity) {

        ID2703125_Product product = getProductById(productId);

        if (product == null) {
            return false;
        }

        product.updateStockQuantity(quantity);

        return true;
    }

    // Update stock status
    public boolean updateStockStatus(
            String productId,
            ID2703125_StockStatus status) {

        ID2703125_Product product = getProductById(productId);

        if (product == null) {
            return false;
        }

        product.updateStockStatus(status);

        return true;
    }

    // View all products
    public List<ID2703125_Product> getAllProducts() {

        return Collections.unmodifiableList(
                new ArrayList<>(products.values())
        );
    }

    // View products by category
    public List<ID2703125_Product> getProductsByCategory(
            ID2703125_ProductCategory category) {

        List<ID2703125_Product> result = new ArrayList<>();

        if (category == null) {
            return result;
        }

        for (ID2703125_Product product : products.values()) {

            if (product.getCategory() == category) {
                result.add(product);
            }
        }

        return result;
    }

    // Search products by name or ID
    public List<ID2703125_Product> searchProduct(String keyword) {

        List<ID2703125_Product> result = new ArrayList<>();

        if (keyword == null || keyword.isBlank()) {
            return result;
        }

        String searchText = keyword.trim().toLowerCase();

        for (ID2703125_Product product : products.values()) {

            boolean matchesId = product.getProductId()
                    .toLowerCase()
                    .contains(searchText);

            boolean matchesName = product.getProductName()
                    .toLowerCase()
                    .contains(searchText);

            if (matchesId || matchesName) {
                result.add(product);
            }
        }

        return result;
    }

    // Get total number of products
    public int getProductCount() {
        return products.size();
    }
}
