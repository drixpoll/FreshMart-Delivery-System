package com.freshmart.patterns;

import com.freshmart.builder.ID2703125_OrderBuilder;
import com.freshmart.decorator.ID2703125_BillComponent;
import com.freshmart.decorator.ID2703125_DeliveryFeeDecorator;
import com.freshmart.decorator.ID2703125_DiscountDecorator;
import com.freshmart.decorator.ID2703125_ProductTotal;
import com.freshmart.decorator.ID2703125_TaxDecorator;
import com.freshmart.enums.ID2703125_OrderStatus;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.observer.ID2703125_OrderStatusObserver;
import com.freshmart.observer.ID2703125_OrderStatusSubject;
import com.freshmart.state.ID2703125_OrderStateContext;
import com.freshmart.strategy.ID2703125_PricingStrategy;
import com.freshmart.strategy.ID2703125_PricingStrategyFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** Focused automated tests for the five mandatory design patterns. */
class ID2703125_PatternsTest {

    private ID2703125_Customer customer() {
        return new ID2703125_Customer("C-PAT", "200012345678", "Pattern Customer",
                "0771234567", "Colombo", "pattern@example.com");
    }

    private ID2703125_Product product() {
        return new ID2703125_Product("P-PAT", "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                new BigDecimal("1200.00"), 20, ID2703125_StockStatus.IN_STOCK);
    }

    private ID2703125_Order order() {
        ID2703125_Product product = product();
        return new ID2703125_OrderBuilder()
                .setOrderId("O-PAT")
                .setCustomer(customer())
                .setDeliveryDate(LocalDate.now().plusDays(1))
                .setDeliveryTimeSlot("09:00 AM - 12:00 PM")
                .addOrderItem(new ID2703125_OrderItem("OI-PAT", product, 2))
                .build();
    }

    // BUILDER PATTERN
    @Test
    void builderCreatesOrderWithConfiguredValues() {
        ID2703125_Order result = order();
        assertEquals("O-PAT", result.getOrderId());
        assertEquals("Pattern Customer", result.getCustomer().getFullName());
        assertEquals(1, result.getOrderItems().size());
        assertEquals(new BigDecimal("2400.00"), result.calculateProductTotal());
    }

    @Test
    void builderRejectsMissingCustomer() {
        ID2703125_OrderBuilder builder = new ID2703125_OrderBuilder()
                .setOrderId("O-MISSING-CUSTOMER")
                .setDeliveryDate(LocalDate.now().plusDays(1))
                .setDeliveryTimeSlot("09:00 AM - 12:00 PM")
                .addOrderItem(new ID2703125_OrderItem("OI-X", product(), 1));
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    // OBSERVER PATTERN
    @Test
    void observerReceivesStatusChange() {
        ID2703125_OrderStatusSubject subject = new ID2703125_OrderStatusSubject();
        AtomicInteger notifications = new AtomicInteger();
        AtomicReference<ID2703125_OrderStatus> observed = new AtomicReference<>();
        ID2703125_OrderStatusObserver observer = (id, oldStatus, newStatus) -> {
            notifications.incrementAndGet();
            observed.set(newStatus);
        };
        subject.addObserver(observer);
        subject.notifyObservers("O-1", ID2703125_OrderStatus.PLACED,
                ID2703125_OrderStatus.OUT_FOR_DELIVERY);
        assertEquals(1, notifications.get());
        assertEquals(ID2703125_OrderStatus.OUT_FOR_DELIVERY, observed.get());
    }

    @Test
    void observerDoesNotNotifyWhenStatusIsUnchanged() {
        ID2703125_OrderStatusSubject subject = new ID2703125_OrderStatusSubject();
        AtomicInteger notifications = new AtomicInteger();
        subject.addObserver((id, oldStatus, newStatus) -> notifications.incrementAndGet());
        subject.notifyObservers("O-1", ID2703125_OrderStatus.PLACED,
                ID2703125_OrderStatus.PLACED);
        assertEquals(0, notifications.get());
    }

    @Test
    void observerCanBeRemoved() {
        ID2703125_OrderStatusSubject subject = new ID2703125_OrderStatusSubject();
        ID2703125_OrderStatusObserver observer = (id, oldStatus, newStatus) -> { };
        subject.addObserver(observer);
        subject.removeObserver(observer);
        assertEquals(0, subject.getObserverCount());
    }

    // STRATEGY PATTERN
    @Test
    void strategyFactoryReturnsCategorySpecificRates() {
        ID2703125_PricingStrategy vegetables = ID2703125_PricingStrategyFactory
                .getStrategy(ID2703125_ProductCategory.VEGETABLES);
        ID2703125_PricingStrategy fruits = ID2703125_PricingStrategyFactory
                .getStrategy(ID2703125_ProductCategory.FRUITS);
        ID2703125_PricingStrategy dairy = ID2703125_PricingStrategyFactory
                .getStrategy(ID2703125_ProductCategory.DAIRY);
        ID2703125_PricingStrategy household = ID2703125_PricingStrategyFactory
                .getStrategy(ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS);
        assertEquals(new BigDecimal("300.00"), vegetables.getDeliveryFee());
        assertEquals(new BigDecimal("350.00"), fruits.getDeliveryFee());
        assertEquals(new BigDecimal("400.00"), dairy.getDeliveryFee());
        assertEquals(new BigDecimal("500.00"), household.getDeliveryFee());
    }


    @Test
    void strategyAppliesDiscountOnlyWhenEligible() {

        ID2703125_PricingStrategy strategy =
                ID2703125_PricingStrategyFactory
                        .getStrategy(ID2703125_ProductCategory.VEGETABLES);

        BigDecimal eligibleDiscount =
                strategy.calculateDiscount(
                        new BigDecimal("10000.00"), true);

        BigDecimal ineligibleDiscount =
                strategy.calculateDiscount(
                        new BigDecimal("10000.00"), false);

        // compareTo() checks numerical equality, ignoring scale.
        assertEquals(
                0,
                eligibleDiscount.compareTo(new BigDecimal("500.00"))
        );

        assertEquals(
                0,
                ineligibleDiscount.compareTo(BigDecimal.ZERO)
        );
    }


    @Test
    void strategyFactoryRejectsNullCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> ID2703125_PricingStrategyFactory.getStrategy(null));
    }

    // STATE PATTERN
    @Test
    void stateTransitionsFromPlacedToOutForDeliveryToDelivered() {
        ID2703125_OrderStateContext context = new ID2703125_OrderStateContext(order());
        assertEquals(ID2703125_OrderStatus.PLACED, context.getStatus());
        context.dispatch();
        assertEquals(ID2703125_OrderStatus.OUT_FOR_DELIVERY, context.getStatus());
        context.deliver();
        assertEquals(ID2703125_OrderStatus.DELIVERED, context.getStatus());
    }

    @Test
    void placedOrderCanBeCancelled() {
        ID2703125_OrderStateContext context = new ID2703125_OrderStateContext(order());
        context.cancel();
        assertEquals(ID2703125_OrderStatus.CANCELLED, context.getStatus());
    }

    @Test
    void placedOrderCannotBeDeliveredBeforeDispatch() {
        ID2703125_OrderStateContext context = new ID2703125_OrderStateContext(order());
        assertThrows(IllegalStateException.class, context::deliver);
    }

    @Test
    void dispatchedOrderCannotBeCancelled() {
        ID2703125_OrderStateContext context = new ID2703125_OrderStateContext(order());
        context.dispatch();
        assertThrows(IllegalStateException.class, context::cancel);
    }

    // DECORATOR PATTERN
    @Test
    void decoratorsComposeDiscountDeliveryAndTax() {
        ID2703125_BillComponent bill = new ID2703125_ProductTotal(new BigDecimal("12000.00"));
        bill = new ID2703125_DiscountDecorator(bill, new BigDecimal("600.00"));
        bill = new ID2703125_DeliveryFeeDecorator(bill, new BigDecimal("300.00"));
        bill = new ID2703125_TaxDecorator(bill, new BigDecimal("585.00"));
        assertEquals(new BigDecimal("12285.00"), bill.getAmount());
        assertTrue(bill.getDescription().contains("Discount"));
        assertTrue(bill.getDescription().contains("Delivery Fee"));
        assertTrue(bill.getDescription().contains("Tax"));
    }

    @Test
    void decoratorRejectsDiscountGreaterThanCurrentAmount() {
        ID2703125_BillComponent base = new ID2703125_ProductTotal(new BigDecimal("100.00"));
        assertThrows(IllegalArgumentException.class,
                () -> new ID2703125_DiscountDecorator(base, new BigDecimal("101.00")));
    }
}
