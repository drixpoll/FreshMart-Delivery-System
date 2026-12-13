package com.freshmart.service;

import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;

import java.math.BigDecimal;
import java.util.List;

public class ID2703125_ProductService {

    private final ID2703125_Inventory inventory;

    // Constructor injection
    public ID2703125_ProductService(
            ID2703125_Inventory inventory) {

        if (inventory == null) {
            throw new IllegalArgumentException(
                    "Inventory is required."
            );
        }

        this.inventory = inventory;
    }

    // Add product
    public void addProduct(ID2703125_Product product) {
        inventory.addProduct(product);
    }

    // Find product
    public ID2703125_Product getProductById(String productId) {

        ID2703125_Product product =
                inventory.getProductById(productId);

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }

        return product;
    }

    // Update product
    public void updateProduct(
            String productId,
            String productName,
            ID2703125_ProductCategory category,
            BigDecimal unitPrice) {

        boolean updated = inventory.updateProduct(
                productId,
                productName,
                category,
                unitPrice
        );

        if (!updated) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }
    }

    // Remove product
    public void removeProduct(String productId) {

        boolean removed = inventory.removeProduct(productId);

        if (!removed) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }
    }

    // Update stock quantity
    public void updateStockQuantity(
            String productId,
            int quantity) {

        boolean updated = inventory.updateStockQuantity(
                productId,
                quantity
        );

        if (!updated) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }
    }

    // Update stock status
    public void updateStockStatus(
            String productId,
            ID2703125_StockStatus status) {

        boolean updated = inventory.updateStockStatus(
                productId,
                status
        );

        if (!updated) {
            throw new IllegalArgumentException(
                    "Product not found."
            );
        }
    }

    // Get all products
    public List<ID2703125_Product> getAllProducts() {
        return inventory.getAllProducts();
    }

    // Filter products by category
    public List<ID2703125_Product> getProductsByCategory(
            ID2703125_ProductCategory category) {

        return inventory.getProductsByCategory(category);
    }

    // Search products
    public List<ID2703125_Product> searchProducts(String keyword) {
        return inventory.searchProduct(keyword);
    }

    // Get product count
    public int getProductCount() {
        return inventory.getProductCount();
    }
}
