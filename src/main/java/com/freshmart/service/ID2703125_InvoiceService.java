package com.freshmart.service;

import com.freshmart.model.ID2703125_Invoice;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.repository.ID2703125_InvoiceRepository;

import java.util.List;

public class ID2703125_InvoiceService {

    private final ID2703125_InvoiceRepository invoiceRepository;
    private final ID2703125_OrderService orderService;

    public ID2703125_InvoiceService(
            ID2703125_InvoiceRepository invoiceRepository,
            ID2703125_OrderService orderService) {

        if (invoiceRepository == null || orderService == null) {
            throw new IllegalArgumentException(
                    "Invoice repository and order service are required."
            );
        }

        this.invoiceRepository = invoiceRepository;
        this.orderService = orderService;
    }

    public ID2703125_Invoice generateInvoice(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required.");
        }

        if (invoiceRepository.findByOrderId(orderId) != null) {
            throw new IllegalStateException(
                    "An invoice already exists for this order."
            );
        }

        ID2703125_Order selectedOrder = null;

        for (ID2703125_Order order : orderService.getAllOrders()) {
            if (order.getOrderId().equals(orderId)) {
                selectedOrder = order;
                break;
            }
        }

        if (selectedOrder == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }

        String invoiceId = String.format(
                "INV%04d",
                invoiceRepository.count() + 1
        );

        ID2703125_Invoice invoice =
                new ID2703125_Invoice(invoiceId, selectedOrder);

        invoice.calculateInvoiceUsingPatterns();
        invoiceRepository.save(invoice);

        return invoice;
    }

    public ID2703125_Invoice getInvoiceById(String invoiceId) {
        return invoiceRepository.findById(invoiceId);
    }

    public ID2703125_Invoice getInvoiceByOrderId(String orderId) {
        return invoiceRepository.findByOrderId(orderId);
    }

    public List<ID2703125_Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<ID2703125_Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    public int getInvoiceCount() {
        return invoiceRepository.count();
    }
}
