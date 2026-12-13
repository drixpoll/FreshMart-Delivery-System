package com.freshmart.model;

import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.enums.ID2703125_OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ID2703125_Order {

    // Order attributes
    private String orderId;
    private ID2703125_Customer customer;
    private List<ID2703125_OrderItem> orderItems;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private ID2703125_OrderStatus orderStatus;

    // Constructor
    public ID2703125_Order(
            String orderId,
            ID2703125_Customer customer,
            LocalDate deliveryDate,
            String deliveryTimeSlot) {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required.");
        }

        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }

        if (deliveryDate == null ||
                !deliveryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Same-day and past delivery dates are not allowed."
            );
        }

        if (deliveryTimeSlot == null ||
                deliveryTimeSlot.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery time slot is required."
            );
        }

        this.orderId = orderId;
        this.customer = customer;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.orderItems = new ArrayList<>();

        // Initial order status
        this.orderStatus = ID2703125_OrderStatus.PLACED;
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }

    public ID2703125_Customer getCustomer() {
        return customer;
    }

    public List<ID2703125_OrderItem> getOrderItems() {
        return Collections.unmodifiableList(orderItems);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public ID2703125_OrderStatus getOrderStatus() {
        return orderStatus;
    }

    // Add an item to the order
    public void addOrderItem(ID2703125_OrderItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null."
            );
        }

        orderItems.add(item);
    }

    // Remove an item using its ID
    public boolean removeOrderItem(String orderItemId) {

        return orderItems.removeIf(
                item -> item.getOrderItemId().equals(orderItemId)
        );
    }

    // Calculate product total
    public BigDecimal calculateProductTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (ID2703125_OrderItem item : orderItems) {
            total = total.add(item.calculateSubtotal());
        }

        return total;
    }

    // Validate order before placement
    public void validateOrder() {

        if (orderItems.isEmpty()) {
            throw new IllegalStateException(
                    "An order must contain at least one product."
            );
        }

        for (ID2703125_OrderItem item : orderItems) {

            if (item.getProduct().getStockStatus() !=
                    ID2703125_StockStatus.IN_STOCK) {

                throw new IllegalStateException(
                        "Product is not In Stock: " +
                                item.getProduct().getProductName()
                );
            }

            if (item.getQuantity() >
                    item.getProduct().getStockQuantity()) {

                throw new IllegalStateException(
                        "Insufficient stock for: " +
                                item.getProduct().getProductName()
                );
            }
        }
    }

    // Cancel order
    public void cancelOrder() {

        if (orderStatus ==
                ID2703125_OrderStatus.OUT_FOR_DELIVERY ||
                orderStatus == ID2703125_OrderStatus.DELIVERED ||
                orderStatus == ID2703125_OrderStatus.CANCELLED) {

            throw new IllegalStateException(
                    "This order cannot be cancelled."
            );
        }

        orderStatus = ID2703125_OrderStatus.CANCELLED;
    }

    // Update order status
    public void updateOrderStatus(
            ID2703125_OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status is required."
            );
        }

        if (orderStatus == ID2703125_OrderStatus.DELIVERED ||
                orderStatus == ID2703125_OrderStatus.CANCELLED) {

            throw new IllegalStateException(
                    "This order is already in a final state."
            );
        }

        if (orderStatus == ID2703125_OrderStatus.OUT_FOR_DELIVERY &&
                newStatus != ID2703125_OrderStatus.DELIVERED) {

            throw new IllegalStateException(
                    "An Out for Delivery order can only be delivered."
            );
        }

        if (newStatus == ID2703125_OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "An existing order cannot return to PLACED."
            );
        }

        orderStatus = newStatus;
    }
}
