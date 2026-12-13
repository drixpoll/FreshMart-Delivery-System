package com.freshmart.model;

import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;

import java.math.BigDecimal;

public class ID2703125_Product {

    // Attributes
    private String productId;
    private String productName;
    private ID2703125_ProductCategory category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private ID2703125_StockStatus stockStatus;

    // Constructor
    public ID2703125_Product(
            String productId,
            String productName,
            ID2703125_ProductCategory category,
            BigDecimal unitPrice,
            int stockQuantity,
            ID2703125_StockStatus stockStatus) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID is required");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (category == null || stockStatus == null) {
            throw new IllegalArgumentException("Category and stock status are required");
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero");
        }

        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }

        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.stockStatus = stockStatus;
    }

    // Getters
    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public ID2703125_ProductCategory getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public ID2703125_StockStatus getStockStatus() {
        return stockStatus;
    }

    // Update product information
    public void updateProduct(
            String productName,
            ID2703125_ProductCategory category,
            BigDecimal unitPrice) {

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (category == null) {
            throw new IllegalArgumentException("Category is required");
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid unit price");
        }

        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
    }

    // Update stock quantity
    public void updateStockQuantity(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        this.stockQuantity = quantity;
    }

    // Update stock status
    public void updateStockStatus(ID2703125_StockStatus status) {

        if (status == null) {
            throw new IllegalArgumentException("Stock status is required");
        }

        this.stockStatus = status;
    }

    // Display product information
    public String getProductDetails() {
        return "Product ID: " + productId +
                "\nProduct Name: " + productName +
                "\nCategory: " + category +
                "\nUnit Price: LKR " + unitPrice +
                "\nStock Quantity: " + stockQuantity +
                "\nStock Status: " + stockStatus;
    }
}
