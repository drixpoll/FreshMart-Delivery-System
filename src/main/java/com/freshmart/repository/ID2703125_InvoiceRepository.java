package com.freshmart.repository;

import com.freshmart.model.ID2703125_Invoice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ID2703125_InvoiceRepository {

    private final Map<String, ID2703125_Invoice> invoices =
            new LinkedHashMap<>();

    public void save(ID2703125_Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        if (invoices.containsKey(invoice.getInvoiceId())) {
            throw new IllegalArgumentException(
                    "Invoice ID already exists: " + invoice.getInvoiceId()
            );
        }

        if (findByOrderId(invoice.getOrder().getOrderId()) != null) {
            throw new IllegalArgumentException(
                    "An invoice already exists for this order."
            );
        }

        invoices.put(invoice.getInvoiceId(), invoice);
    }

    public ID2703125_Invoice findById(String invoiceId) {
        return invoices.get(invoiceId);
    }

    public ID2703125_Invoice findByOrderId(String orderId) {
        for (ID2703125_Invoice invoice : invoices.values()) {
            if (invoice.getOrder().getOrderId().equals(orderId)) {
                return invoice;
            }
        }
        return null;
    }

    public List<ID2703125_Invoice> findAll() {
        return Collections.unmodifiableList(
                new ArrayList<>(invoices.values())
        );
    }

    public boolean existsById(String invoiceId) {
        return invoices.containsKey(invoiceId);
    }

    public int count() {
        return invoices.size();
    }
}
