package com.freshmart.repository;

import com.freshmart.model.ID2703125_Customer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ID2703125_CustomerRepository {

    private final Map<String, ID2703125_Customer> customers;

    public ID2703125_CustomerRepository() {
        customers = new LinkedHashMap<>();
    }

    // Register customer
    public void save(ID2703125_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        if (customers.containsKey(customer.getCustomerId())) {
            throw new IllegalArgumentException(
                    "Customer ID already exists."
            );
        }

        if (findByNic(customer.getNic()) != null) {
            throw new IllegalArgumentException(
                    "A customer with this NIC already exists."
            );
        }

        customers.put(customer.getCustomerId(), customer);
    }

    // Find customer by ID
    public ID2703125_Customer findById(String customerId) {
        return customers.get(customerId);
    }

    // Find customer by NIC
    public ID2703125_Customer findByNic(String nic) {

        if (nic == null || nic.isBlank()) {
            return null;
        }

        for (ID2703125_Customer customer : customers.values()) {

            if (customer.getNic().equalsIgnoreCase(nic.trim())) {
                return customer;
            }
        }

        return null;
    }

    // Get all customers
    public List<ID2703125_Customer> findAll() {

        return Collections.unmodifiableList(
                new ArrayList<>(customers.values())
        );
    }

    // Update customer
    public boolean update(ID2703125_Customer customer) {

        if (customer == null ||
                !customers.containsKey(customer.getCustomerId())) {
            return false;
        }

        customers.put(customer.getCustomerId(), customer);
        return true;
    }

    // Delete customer
    public boolean deleteById(String customerId) {

        return customers.remove(customerId) != null;
    }

    // Total customer count
    public int count() {
        return customers.size();
    }
}
