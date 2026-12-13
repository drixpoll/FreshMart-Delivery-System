
package com.freshmart.service;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.repository.ID2703125_CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ID2703125_CustomerServiceTest {

    private ID2703125_CustomerRepository repository;
    private ID2703125_CustomerService customerService;

    @BeforeEach
    void setUp() {
        repository = new ID2703125_CustomerRepository();
        customerService = new ID2703125_CustomerService(repository);
    }

    private ID2703125_Customer createCustomer(
            String customerId,
            String nic) {

        return new ID2703125_Customer(
                customerId,
                nic,
                "Test Customer",
                "0761234567",
                "Dankotuwa",
                "test@example.com"
        );
    }

    // Test 1: Register customer successfully
    @Test
    void shouldRegisterCustomerSuccessfully() {

        ID2703125_Customer customer =
                createCustomer("CUS-001", "200105703594");

        assertDoesNotThrow(
                () -> customerService.registerCustomer(customer)
        );

        assertEquals(1, customerService.getCustomerCount());
    }

    // Test 2: Reject null customer
    @Test
    void shouldRejectNullCustomer() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(null)
        );

        assertEquals(0, customerService.getCustomerCount());
    }

    // Test 3: Reject duplicate customer ID
    @Test
    void shouldRejectDuplicateCustomerId() {

        ID2703125_Customer first =
                createCustomer("CUS-002", "200105703594");

        ID2703125_Customer second =
                createCustomer("CUS-002", "199905703594");

        customerService.registerCustomer(first);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(second)
        );

        assertEquals(1, customerService.getCustomerCount());
    }

    // Test 4: Reject duplicate NIC
    @Test
    void shouldRejectDuplicateNic() {

        ID2703125_Customer first =
                createCustomer("CUS-003", "200105703594");

        ID2703125_Customer second =
                createCustomer("CUS-004", "200105703594");

        customerService.registerCustomer(first);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(second)
        );

        assertEquals(1, customerService.getCustomerCount());
    }

    // Test 5: Find customer by ID
    @Test
    void shouldFindCustomerById() {

        ID2703125_Customer customer =
                createCustomer("CUS-005", "200105703594");

        customerService.registerCustomer(customer);

        ID2703125_Customer result =
                customerService.getCustomerById("CUS-005");

        assertEquals("CUS-005", result.getCustomerId());
        assertEquals("Test Customer", result.getFullName());
    }

    // Test 6: Find customer by NIC
    @Test
    void shouldFindCustomerByNic() {

        ID2703125_Customer customer =
                createCustomer("CUS-006", "200105703594");

        customerService.registerCustomer(customer);

        ID2703125_Customer result =
                customerService.getCustomerByNic("200105703594");

        assertEquals("CUS-006", result.getCustomerId());
        assertEquals("200105703594", result.getNic());
    }

    // Test 7: Reject unknown customer ID
    @Test
    void shouldRejectUnknownCustomerId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById("UNKNOWN")
        );
    }

    // Test 8: Reject unknown NIC
    @Test
    void shouldRejectUnknownNic() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerByNic("UNKNOWN")
        );
    }

    // Test 9: Update customer details
    @Test
    void shouldUpdateCustomerDetails() {

        ID2703125_Customer customer =
                createCustomer("CUS-009", "200105703594");

        customerService.registerCustomer(customer);

        customerService.updateCustomer(
                "CUS-009",
                "Updated Customer",
                "0771234567",
                "Colombo",
                "updated@example.com"
        );

        ID2703125_Customer updated =
                customerService.getCustomerById("CUS-009");

        assertEquals("Updated Customer", updated.getFullName());
        assertEquals("0771234567", updated.getContactNumber());
        assertEquals("Colombo", updated.getDeliveryAddress());
        assertEquals("updated@example.com", updated.getEmailAddress());
    }

    // Test 10: Reject invalid update
    @Test
    void shouldRejectInvalidCustomerUpdate() {

        ID2703125_Customer customer =
                createCustomer("CUS-010", "200105703594");

        customerService.registerCustomer(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(
                        "CUS-010",
                        "",
                        "0771234567",
                        "Colombo",
                        "updated@example.com"
                )
        );

        assertEquals(
                "Test Customer",
                customerService.getCustomerById("CUS-010").getFullName()
        );
    }

    // Test 11: Get all customers
    @Test
    void shouldReturnAllCustomers() {

        customerService.registerCustomer(
                createCustomer("CUS-011-A", "200105703594")
        );

        customerService.registerCustomer(
                createCustomer("CUS-011-B", "199905703594")
        );

        List<ID2703125_Customer> customers =
                customerService.getAllCustomers();

        assertEquals(2, customers.size());
    }

    // Test 12: Delete customer
    @Test
    void shouldDeleteCustomerSuccessfully() {

        customerService.registerCustomer(
                createCustomer("CUS-012", "200105703594")
        );

        customerService.deleteCustomer("CUS-012");

        assertEquals(0, customerService.getCustomerCount());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById("CUS-012")
        );
    }

    // Test 13: Reject deletion of unknown customer
    @Test
    void shouldRejectDeletingUnknownCustomer() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.deleteCustomer("UNKNOWN")
        );

        assertEquals(0, customerService.getCustomerCount());
    }

    // Test 14: Customer details should be formatted
    @Test
    void shouldGenerateCustomerDetails() {

        ID2703125_Customer customer =
                createCustomer("CUS-014", "200105703594");

        String details = customer.getCustomerDetails();

        assertTrue(details.contains("CUS-014"));
        assertTrue(details.contains("200105703594"));
        assertTrue(details.contains("Test Customer"));
        assertTrue(details.contains("test@example.com"));
    }

    // Test 15: Customer count
    @Test
    void shouldReturnCorrectCustomerCount() {

        assertEquals(0, customerService.getCustomerCount());

        customerService.registerCustomer(
                createCustomer("CUS-015-A", "200105703594")
        );

        customerService.registerCustomer(
                createCustomer("CUS-015-B", "199905703594")
        );

        assertEquals(2, customerService.getCustomerCount());
    }
}
