package com.freshmart.model;

public class ID2703125_Customer {

    // Customer attributes
    private String customerId;
    private String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String emailAddress;

    // Constructor
    public ID2703125_Customer(
            String customerId,
            String nic,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String emailAddress) {

        validateRequiredField(customerId, "Customer ID");
        validateRequiredField(nic, "NIC");
        validateRequiredField(fullName, "Full name");
        validateRequiredField(contactNumber, "Contact number");
        validateRequiredField(deliveryAddress, "Delivery address");
        validateRequiredField(emailAddress, "Email address");

        this.customerId = customerId.trim();
        this.nic = nic.trim();
        this.fullName = fullName.trim();
        this.contactNumber = contactNumber.trim();
        this.deliveryAddress = deliveryAddress.trim();
        this.emailAddress = emailAddress.trim();
    }

    // Required field validation
    private void validateRequiredField(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }
    }

    // Getters
    public String getCustomerId() {
        return customerId;
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    // Update customer information
    public void updateCustomerDetails(
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String emailAddress) {

        validateRequiredField(fullName, "Full name");
        validateRequiredField(contactNumber, "Contact number");
        validateRequiredField(deliveryAddress, "Delivery address");
        validateRequiredField(emailAddress, "Email address");

        this.fullName = fullName.trim();
        this.contactNumber = contactNumber.trim();
        this.deliveryAddress = deliveryAddress.trim();
        this.emailAddress = emailAddress.trim();
    }

    // Display customer information
    public String getCustomerDetails() {

        return "Customer ID: " + customerId +
                "\nNIC: " + nic +
                "\nFull Name: " + fullName +
                "\nContact Number: " + contactNumber +
                "\nDelivery Address: " + deliveryAddress +
                "\nEmail Address: " + emailAddress;
    }
}
