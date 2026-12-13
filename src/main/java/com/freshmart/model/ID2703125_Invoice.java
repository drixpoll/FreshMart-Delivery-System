package com.freshmart.model;

import com.freshmart.decorator.ID2703125_BillComponent;
import com.freshmart.decorator.ID2703125_ProductTotal;
import com.freshmart.decorator.ID2703125_DiscountDecorator;
import com.freshmart.decorator.ID2703125_DeliveryFeeDecorator;
import com.freshmart.decorator.ID2703125_TaxDecorator;
import com.freshmart.strategy.ID2703125_PricingStrategy;
import com.freshmart.strategy.ID2703125_PricingStrategyFactory;
import com.freshmart.enums.ID2703125_ProductCategory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class ID2703125_Invoice {

    private final String invoiceId;
    private final ID2703125_Order order;
    private final LocalDate invoiceDate;

    private BigDecimal productTotal;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal taxAmount;
    private BigDecimal finalPayableAmount;

    public ID2703125_Invoice(String invoiceId, ID2703125_Order order) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID is required.");
        }
        if (order == null) {
            throw new IllegalArgumentException("Order is required.");
        }
        if (order.getOrderItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot generate invoice without order items."
            );
        }

        this.invoiceId = invoiceId;
        this.order = order;
        this.invoiceDate = LocalDate.now();
        this.productTotal = order.calculateProductTotal();
        this.discountAmount = BigDecimal.ZERO;
        this.deliveryFee = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.finalPayableAmount =
                productTotal.setScale(2, RoundingMode.HALF_UP);
    }

    public String getInvoiceId() { return invoiceId; }
    public ID2703125_Order getOrder() { return order; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public BigDecimal getProductTotal() { return productTotal; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getFinalPayableAmount() { return finalPayableAmount; }

    public void calculateInvoice(
            BigDecimal discountAmount,
            BigDecimal deliveryFee,
            BigDecimal taxAmount) {

        if (discountAmount == null || deliveryFee == null || taxAmount == null) {
            throw new IllegalArgumentException(
                    "Invoice calculation values cannot be null."
            );
        }

        if (discountAmount.compareTo(BigDecimal.ZERO) < 0
                || deliveryFee.compareTo(BigDecimal.ZERO) < 0
                || taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Invoice amounts cannot be negative."
            );
        }

        if (discountAmount.compareTo(productTotal) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed product total."
            );
        }

        this.discountAmount = discountAmount;
        this.deliveryFee = deliveryFee;
        this.taxAmount = taxAmount;
        this.finalPayableAmount = productTotal
                .subtract(discountAmount)
                .add(deliveryFee)
                .add(taxAmount)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void calculateInvoiceUsingPatterns() {
        if (order.getOrderItems().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot calculate invoice without products."
            );
        }

        ID2703125_ProductCategory category =
                order.getOrderItems().get(0).getProduct().getCategory();

        for (ID2703125_OrderItem item : order.getOrderItems()) {
            if (item.getProduct().getCategory() != category) {
                throw new IllegalStateException(
                        "Mixed-category orders are not supported yet."
                );
            }
        }

        ID2703125_PricingStrategy strategy =
                ID2703125_PricingStrategyFactory.getStrategy(category);

        BigDecimal calculatedProductTotal = order.calculateProductTotal();

        boolean discountEligible = calculatedProductTotal.compareTo(
                new BigDecimal("10000.00")
        ) > 0;

        BigDecimal calculatedDiscount = strategy.calculateDiscount(
                calculatedProductTotal,
                discountEligible
        );

        BigDecimal calculatedDeliveryFee = strategy.getDeliveryFee();

        BigDecimal taxableAmount = calculatedProductTotal
                .subtract(calculatedDiscount)
                .add(calculatedDeliveryFee);

        BigDecimal calculatedTax = strategy.calculateTax(taxableAmount);

        ID2703125_BillComponent bill =
                new ID2703125_ProductTotal(calculatedProductTotal);

        bill = new ID2703125_DiscountDecorator(bill, calculatedDiscount);
        bill = new ID2703125_DeliveryFeeDecorator(bill, calculatedDeliveryFee);
        bill = new ID2703125_TaxDecorator(bill, calculatedTax);

        this.productTotal = calculatedProductTotal;
        this.discountAmount = calculatedDiscount;
        this.deliveryFee = calculatedDeliveryFee;
        this.taxAmount = calculatedTax;
        this.finalPayableAmount =
                bill.getAmount().setScale(2, RoundingMode.HALF_UP);
    }

    public String generateInvoice() {
        StringBuilder invoice = new StringBuilder();

        invoice.append("========================================\n");
        invoice.append("             FRESHMART INVOICE\n");
        invoice.append("========================================\n");
        invoice.append("Invoice ID: ").append(invoiceId).append("\n");
        invoice.append("Invoice Date: ").append(invoiceDate).append("\n");
        invoice.append("Order ID: ").append(order.getOrderId()).append("\n");
        invoice.append("Delivery Date: ").append(order.getDeliveryDate()).append("\n");
        invoice.append("Delivery Slot: ").append(order.getDeliveryTimeSlot()).append("\n");

        invoice.append("----------------------------------------\n");
        invoice.append("CUSTOMER DETAILS\n");
        invoice.append("----------------------------------------\n");
        invoice.append(order.getCustomer().getCustomerDetails()).append("\n");

        invoice.append("----------------------------------------\n");
        invoice.append("PRODUCT DETAILS\n");
        invoice.append("----------------------------------------\n");

        for (ID2703125_OrderItem item : order.getOrderItems()) {
            ID2703125_Product product = item.getProduct();

            invoice.append(product.getProductName())
                    .append(" | Category: ").append(product.getCategory())
                    .append(" | Unit Price: LKR ").append(item.getUnitPrice())
                    .append(" | Quantity: ").append(item.getQuantity())
                    .append(" | Subtotal: LKR ").append(item.calculateSubtotal())
                    .append("\n");
        }

        invoice.append("----------------------------------------\n");
        invoice.append("Product Total: LKR ").append(productTotal).append("\n");
        invoice.append("Discount: LKR ").append(discountAmount).append("\n");
        invoice.append("Delivery Fee: LKR ").append(deliveryFee).append("\n");
        invoice.append("Tax: LKR ").append(taxAmount).append("\n");
        invoice.append("----------------------------------------\n");
        invoice.append("FINAL PAYABLE: LKR ")
                .append(finalPayableAmount).append("\n");
        invoice.append("========================================\n");

        return invoice.toString();
    }
}
