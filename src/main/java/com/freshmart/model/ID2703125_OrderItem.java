package com.freshmart.model;

import java.math.BigDecimal;

public class ID2703125_OrderItem {

    private String orderItemId;
    private ID2703125_Product product;
    private int quantity;
    private BigDecimal unitPrice;

    // Constructor
    public ID2703125_OrderItem(
            String orderItemId,
            ID2703125_Product product,
            int quantity) {

        if (orderItemId == null || orderItemId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order item ID is required."
            );
        }

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product is required."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        this.orderItemId = orderItemId;
        this.product = product;
        this.quantity = quantity;

        // Preserve the product price at order time
        this.unitPrice = product.getUnitPrice();
    }

    // Getters
    public String getOrderItemId() {
        return orderItemId;
    }

    public ID2703125_Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    // Calculate item subtotal
    public BigDecimal calculateSubtotal() {

        return unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );
    }

    // Update quantity
    public void updateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        this.quantity = quantity;
    }

    // Display item details
    public String getItemDetails() {

        return "Product: " + product.getProductName() +
                "\nQuantity: " + quantity +
                "\nUnit Price: LKR " + unitPrice +
                "\nSubtotal: LKR " + calculateSubtotal();
    }
}
