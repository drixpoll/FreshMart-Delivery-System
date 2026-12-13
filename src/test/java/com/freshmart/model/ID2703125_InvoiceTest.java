
package com.freshmart.model;

import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ID2703125_InvoiceTest {

    private ID2703125_Customer createCustomer() {
        return new ID2703125_Customer(
                "CUS-TEST",
                "200105703594",
                "Test Customer",
                "0761234567",
                "Dankotuwa",
                "test@example.com"
        );
    }

    private ID2703125_Product createProduct(
            String productId,
            String name,
            ID2703125_ProductCategory category,
            String price) {

        return new ID2703125_Product(
                productId,
                name,
                category,
                new BigDecimal(price),
                100,
                ID2703125_StockStatus.IN_STOCK
        );
    }

    private ID2703125_Order createOrderWithProduct(
            String orderId,
            ID2703125_Product product,
            int quantity) {

        ID2703125_Order order = new ID2703125_Order(
                orderId,
                createCustomer(),
                LocalDate.now().plusDays(1),
                "09:00 AM - 12:00 PM"
        );

        order.addOrderItem(
                new ID2703125_OrderItem(
                        "ITEM-TEST",
                        product,
                        quantity
                )
        );

        return order;
    }

    private void assertMoney(
            String expected,
            BigDecimal actual) {

        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Expected LKR " + expected + " but got LKR " + actual
        );
    }

    // Test 1: Invoice creation
    @Test
    void shouldCreateInvoiceSuccessfully() {

        ID2703125_Product product = createProduct(
                "P001",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-001", product, 10);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-001", order);

        assertEquals("INV-001", invoice.getInvoiceId());
        assertEquals(order, invoice.getOrder());

        assertMoney("12000", invoice.getProductTotal());
    }

    // Test 2: Reject blank invoice ID
    @Test
    void shouldRejectBlankInvoiceId() {

        ID2703125_Product product = createProduct(
                "P002",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-002", product, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new ID2703125_Invoice(" ", order)
        );
    }

    // Test 3: Reject null order
    @Test
    void shouldRejectNullOrder() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ID2703125_Invoice("INV-003", null)
        );
    }

    // Test 4: Reject order without products
    @Test
    void shouldRejectOrderWithoutItems() {

        ID2703125_Order order = new ID2703125_Order(
                "ORD-004",
                createCustomer(),
                LocalDate.now().plusDays(1),
                "09:00 AM - 12:00 PM"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new ID2703125_Invoice("INV-004", order)
        );
    }

    // Test 5: Calculate invoice amounts
    @Test
    void shouldCalculateInvoiceAmountsCorrectly() {

        ID2703125_Product product = createProduct(
                "P005",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-005", product, 10);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-005", order);

        invoice.calculateInvoice(
                new BigDecimal("600"),
                new BigDecimal("300"),
                new BigDecimal("585")
        );

        assertMoney("12000", invoice.getProductTotal());
        assertMoney("600", invoice.getDiscountAmount());
        assertMoney("300", invoice.getDeliveryFee());
        assertMoney("585", invoice.getTaxAmount());
        assertMoney("12285", invoice.getFinalPayableAmount());
    }

    // Test 6: Reject negative amounts
    @Test
    void shouldRejectNegativeInvoiceAmounts() {

        ID2703125_Product product = createProduct(
                "P006",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-006", product, 1);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-006", order);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoice.calculateInvoice(
                        new BigDecimal("-10"),
                        new BigDecimal("300"),
                        new BigDecimal("5")
                )
        );
    }

    // Test 7: Discount cannot exceed product total
    @Test
    void shouldRejectDiscountGreaterThanProductTotal() {

        ID2703125_Product product = createProduct(
                "P007",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1000"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-007", product, 1);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-007", order);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoice.calculateInvoice(
                        new BigDecimal("1500"),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    // Test 8: LKR 10,000 should not receive discount
    @Test
    void shouldNotApplyDiscountAtExactly10000() {

        ID2703125_Product product = createProduct(
                "P008",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "10000"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-008", product, 1);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-008", order);

        invoice.calculateInvoiceUsingPatterns();

        assertMoney("10000", invoice.getProductTotal());
        assertMoney("0", invoice.getDiscountAmount());
        assertMoney("300", invoice.getDeliveryFee());
        assertMoney("515", invoice.getTaxAmount());
        assertMoney("10815", invoice.getFinalPayableAmount());
    }

    // Test 9: LKR 10,001 should receive 5% discount
    @Test
    void shouldApplyDiscountAbove10000() {

        ID2703125_Product product = createProduct(
                "P009",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "10001"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-009", product, 1);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-009", order);

        invoice.calculateInvoiceUsingPatterns();

        assertMoney("10001", invoice.getProductTotal());
        assertMoney("500.05", invoice.getDiscountAmount());
        assertMoney("300", invoice.getDeliveryFee());
        assertMoney("490.0475", invoice.getTaxAmount());
        assertMoney("10291", invoice.getFinalPayableAmount());
    }

    // Test 10: Reject mixed-category order
    @Test
    void shouldRejectMixedCategoryOrder() {

        ID2703125_Product vegetables = createProduct(
                "P010",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Product fruits = createProduct(
                "P011",
                "Apple",
                ID2703125_ProductCategory.FRUITS,
                "500"
        );

        ID2703125_Order order = new ID2703125_Order(
                "ORD-010",
                createCustomer(),
                LocalDate.now().plusDays(1),
                "09:00 AM - 12:00 PM"
        );

        order.addOrderItem(
                new ID2703125_OrderItem("ITEM-010", vegetables, 1)
        );

        order.addOrderItem(
                new ID2703125_OrderItem("ITEM-011", fruits, 1)
        );

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-010", order);

        assertThrows(
                IllegalStateException.class,
                invoice::calculateInvoiceUsingPatterns
        );
    }

    // Test 11: Invoice text generation
    @Test
    void shouldGenerateInvoiceText() {

        ID2703125_Product product = createProduct(
                "P012",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                "1200"
        );

        ID2703125_Order order =
                createOrderWithProduct("ORD-012", product, 10);

        ID2703125_Invoice invoice =
                new ID2703125_Invoice("INV-012", order);

        invoice.calculateInvoiceUsingPatterns();

        String invoiceText = invoice.generateInvoice();

        assertTrue(invoiceText.contains("FRESHMART INVOICE"));
        assertTrue(invoiceText.contains("INV-012"));
        assertTrue(invoiceText.contains("Carrot"));
        assertTrue(invoiceText.contains("FINAL PAYABLE"));
    }
}
