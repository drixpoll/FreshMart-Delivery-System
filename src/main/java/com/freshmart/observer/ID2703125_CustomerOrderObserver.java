package com.freshmart.observer;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_CustomerOrderObserver
        implements ID2703125_OrderStatusObserver {

    private final ID2703125_Customer customer;

    public ID2703125_CustomerOrderObserver(
            ID2703125_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        this.customer = customer;
    }

    @Override
    public void update(
            String orderId,
            ID2703125_OrderStatus oldStatus,
            ID2703125_OrderStatus newStatus) {

        System.out.println("\n========== ORDER NOTIFICATION ==========");
        System.out.println("Customer: " + customer.getFullName());
        System.out.println("Order ID: " + orderId);
        System.out.println("Previous Status: " + oldStatus);
        System.out.println("New Status: " + newStatus);
        System.out.println("Message: Your order status has been updated.");
        System.out.println("========================================\n");
    }
}
