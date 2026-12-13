package com.freshmart.service;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.repository.ID2703125_CustomerRepository;

import java.util.List;

public class ID2703125_CustomerService {

    private final ID2703125_CustomerRepository customerRepository;

    // Constructor injection
    public ID2703125_CustomerService(
            ID2703125_CustomerRepository customerRepository) {

        if (customerRepository == null) {
            throw new IllegalArgumentException(
                    "Customer repository is required."
            );
        }

        this.customerRepository = customerRepository;
    }

    // Register customer
    public void registerCustomer(ID2703125_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer details are required."
            );
        }

        if (customerRepository.findById(
                customer.getCustomerId()) != null) {

            throw new IllegalArgumentException(
                    "Customer ID already exists."
            );
        }

        if (customerRepository.findByNic(
                customer.getNic()) != null) {

            throw new IllegalArgumentException(
                    "NIC already registered."
            );
        }

        customerRepository.save(customer);
    }

    // Find customer by ID
    public ID2703125_Customer getCustomerById(String customerId) {

        ID2703125_Customer customer =
                customerRepository.findById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer not found."
            );
        }

        return customer;
    }

    // Find customer by NIC
    public ID2703125_Customer getCustomerByNic(String nic) {

        ID2703125_Customer customer =
                customerRepository.findByNic(nic);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer not found."
            );
        }

        return customer;
    }

    // Update customer details
    public void updateCustomer(
            String customerId,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String emailAddress) {

        ID2703125_Customer customer =
                getCustomerById(customerId);

        customer.updateCustomerDetails(
                fullName,
                contactNumber,
                deliveryAddress,
                emailAddress
        );

        customerRepository.update(customer);
    }

    // Get all customers
    public List<ID2703125_Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Delete customer
    public void deleteCustomer(String customerId) {

        getCustomerById(customerId);

        customerRepository.deleteById(customerId);
    }

    // Get customer count
    public int getCustomerCount() {
        return customerRepository.count();
    }
}
