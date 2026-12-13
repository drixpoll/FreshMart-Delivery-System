package com.freshmart.repository;

import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_Customer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ID2703125_OrderRepository {

    private final Map<String, ID2703125_Order> orders;

    public ID2703125_OrderRepository() {
        orders = new LinkedHashMap<>();
    }

    // Save order
    public void save(ID2703125_Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        if (orders.containsKey(order.getOrderId())) {
            throw new IllegalArgumentException(
                    "Order ID already exists."
            );
        }

        orders.put(order.getOrderId(), order);
    }

    // Find order by ID
    public ID2703125_Order findById(String orderId) {
        return orders.get(orderId);
    }

    // Get all orders
    public List<ID2703125_Order> findAll() {

        return Collections.unmodifiableList(
                new ArrayList<>(orders.values())
        );
    }

    // Get customer's order history
    public List<ID2703125_Order> findByCustomer(
            ID2703125_Customer customer) {

        List<ID2703125_Order> result = new ArrayList<>();

        if (customer == null) {
            return result;
        }

        for (ID2703125_Order order : orders.values()) {

            if (order.getCustomer().getCustomerId()
                    .equals(customer.getCustomerId())) {

                result.add(order);
            }
        }

        return result;
    }

    // Check whether an order exists
    public boolean existsById(String orderId) {
        return orders.containsKey(orderId);
    }

    // Total order count
    public int count() {
        return orders.size();
    }
}
