
package com.freshmart.integration;

import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Invoice;

import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.enums.ID2703125_OrderStatus;

import com.freshmart.repository.ID2703125_OrderRepository;
import com.freshmart.repository.ID2703125_InvoiceRepository;

import com.freshmart.service.ID2703125_ProductService;
import com.freshmart.service.ID2703125_OrderService;
import com.freshmart.service.ID2703125_InvoiceService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ID2703125_FreshMartIntegrationTest {

    private ID2703125_Inventory inventory;
    private ID2703125_ProductService productService;
    private ID2703125_OrderService orderService;
    private ID2703125_InvoiceService invoiceService;

    @BeforeEach
    void setUp() {

        // Shared Inventory
        inventory = new ID2703125_Inventory();

        // Product Service
        productService =
                new ID2703125_ProductService(inventory);

        // Order Service uses the same Inventory
        ID2703125_OrderRepository orderRepository =
                new ID2703125_OrderRepository();

        orderService = new ID2703125_OrderService(
                orderRepository,
                inventory
        );

        // Invoice Service
        ID2703125_InvoiceRepository invoiceRepository =
                new ID2703125_InvoiceRepository();

        invoiceService = new ID2703125_InvoiceService(
                invoiceRepository,
                orderService
        );
    }

    @Test
    void shouldCompleteProductOrderAndInvoiceWorkflow() {

        // STEP 1: Register Product
        ID2703125_Product product =
                new ID2703125_Product(
                        "INT-P001",
                        "Fresh Carrot",
                        ID2703125_ProductCategory.VEGETABLES,
                        new BigDecimal("1250.00"),
                        10,
                        ID2703125_StockStatus.IN_STOCK
                );

        productService.addProduct(product);

        assertEquals(1, productService.getProductCount());
        assertEquals(10, product.getStockQuantity());

        // STEP 2: Create Customer for Order
        ID2703125_Customer customer =
                new ID2703125_Customer(
                        "INT-C001",
                        "200012345678",
                        "Integration Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        "integration@test.com"
                );

        // STEP 3: Create Order
        ID2703125_Order order =
                new ID2703125_Order(
                        "INT-ORD001",
                        customer,
                        LocalDate.now().plusDays(2),
                        "09:00 AM - 12:00 PM"
                );

        ID2703125_OrderItem orderItem =
                new ID2703125_OrderItem(
                        "INT-ITEM001",
                        product,
                        2
                );

        order.addOrderItem(orderItem);

        // STEP 4: Place Order
        orderService.placeOrder(order);

        assertEquals(
                ID2703125_OrderStatus.PLACED,
                orderService.getOrderById("INT-ORD001").getOrderStatus()
        );

        // STEP 5: Verify Stock Deduction
        assertEquals(8, product.getStockQuantity());

        assertSame(
                product,
                productService.getProductById("INT-P001")
        );

        // STEP 6: Verify Product Total
        assertEquals(
                new BigDecimal("2500.00"),
                order.calculateProductTotal()
        );

        // STEP 7: Generate Invoice
        ID2703125_Invoice invoice =
                invoiceService.generateInvoice("INT-ORD001");

        assertNotNull(invoice);

        assertEquals("INV0001", invoice.getInvoiceId());

        assertEquals(
                "INT-ORD001",
                invoice.getOrder().getOrderId()
        );

        // STEP 8: Verify Invoice Amounts
        assertEquals(
                new BigDecimal("2500.00"),
                invoice.getProductTotal()
        );

        BigDecimal expectedFinalAmount =
                invoice.getProductTotal()
                        .subtract(invoice.getDiscountAmount())
                        .add(invoice.getDeliveryFee())
                        .add(invoice.getTaxAmount())
                        .setScale(2);

        assertEquals(
                expectedFinalAmount,
                invoice.getFinalPayableAmount()
        );

        // STEP 9: Verify Invoice Repository
        assertEquals(1, invoiceService.getInvoiceCount());

        assertNotNull(
                invoiceService.getInvoiceByOrderId("INT-ORD001")
        );

        assertNotNull(
                invoiceService.getInvoiceById("INV0001")
        );

        // STEP 10: Verify Invoice Text
        String invoiceText = invoice.generateInvoice();

        assertTrue(invoiceText.contains("FRESHMART INVOICE"));
        assertTrue(invoiceText.contains("Fresh Carrot"));
        assertTrue(invoiceText.contains("INT-ORD001"));
        assertTrue(invoiceText.contains("FINAL PAYABLE"));
    }

    @Test
    void shouldRejectGeneratingDuplicateInvoice() {

        ID2703125_Product product =
                new ID2703125_Product(
                        "INT-P002",
                        "Fresh Potato",
                        ID2703125_ProductCategory.VEGETABLES,
                        new BigDecimal("200.00"),
                        20,
                        ID2703125_StockStatus.IN_STOCK
                );

        productService.addProduct(product);

        ID2703125_Customer customer =
                new ID2703125_Customer(
                        "INT-C002",
                        "200012345679",
                        "Duplicate Invoice Customer",
                        "0771234568",
                        "Colombo, Sri Lanka",
                        "duplicate@test.com"
                );

        ID2703125_Order order =
                new ID2703125_Order(
                        "INT-ORD002",
                        customer,
                        LocalDate.now().plusDays(3),
                        "01:00 PM - 04:00 PM"
                );

        order.addOrderItem(
                new ID2703125_OrderItem(
                        "INT-ITEM002",
                        product,
                        2
                )
        );

        orderService.placeOrder(order);

        invoiceService.generateInvoice("INT-ORD002");

        assertThrows(
                IllegalStateException.class,
                () -> invoiceService.generateInvoice("INT-ORD002")
        );

        assertEquals(1, invoiceService.getInvoiceCount());
    }

    @Test
    void shouldRejectInvoiceForUnknownOrder() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceService.generateInvoice("UNKNOWN-ORDER")
        );

        assertEquals(0, invoiceService.getInvoiceCount());
    }
}
