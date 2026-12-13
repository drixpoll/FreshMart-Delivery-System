package com.freshmart.builder;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ID2703125_OrderBuilder {

    private String orderId;
    private ID2703125_Customer customer;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;

    private final List<ID2703125_OrderItem> orderItems =
            new ArrayList<>();

    public ID2703125_OrderBuilder setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public ID2703125_OrderBuilder setCustomer(
            ID2703125_Customer customer) {
        this.customer = customer;
        return this;
    }

    public ID2703125_OrderBuilder setDeliveryDate(
            LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public ID2703125_OrderBuilder setDeliveryTimeSlot(
            String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
        return this;
    }

    public ID2703125_OrderBuilder addOrderItem(
            ID2703125_OrderItem orderItem) {

        if (orderItem == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null."
            );
        }

        orderItems.add(orderItem);
        return this;
    }

    public ID2703125_Order build() {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required."
            );
        }

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer is required."
            );
        }

        if (deliveryDate == null) {
            throw new IllegalArgumentException(
                    "Delivery date is required."
            );
        }

        if (deliveryTimeSlot == null
                || deliveryTimeSlot.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery time slot is required."
            );
        }

        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one product is required."
            );
        }

        ID2703125_Order order = new ID2703125_Order(
                orderId,
                customer,
                deliveryDate,
                deliveryTimeSlot
        );

        for (ID2703125_OrderItem item : orderItems) {
            order.addOrderItem(item);
        }

        order.validateOrder();

        return order;
    }
}
