package com.freshmart.service;

import com.freshmart.enums.ID2703125_OrderStatus;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.repository.ID2703125_OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ID2703125_OrderServiceTest {

    private ID2703125_Inventory inventory;
    private ID2703125_OrderRepository repository;
    private ID2703125_OrderService orderService;
    private ID2703125_Customer customer;
    private ID2703125_Product product;

    @BeforeEach
    void setUp() {

        inventory = new ID2703125_Inventory();
        repository = new ID2703125_OrderRepository();

        orderService = new ID2703125_OrderService(
                repository,
                inventory
        );

        customer = new ID2703125_Customer(
                "CUS-TEST",
                "200105703594",
                "Test Customer",
                "0761234567",
                "Dankotuwa",
                "test@example.com"
        );

        product = new ID2703125_Product(
                "PROD-TEST",
                "Carrot",
                ID2703125_ProductCategory.VEGETABLES,
                new BigDecimal("1200"),
                100,
                ID2703125_StockStatus.IN_STOCK
        );

        inventory.addProduct(product);
    }

    private ID2703125_Order createOrder(
            String orderId,
            int quantity) {

        ID2703125_Order order = new ID2703125_Order(
                orderId,
                customer,
                LocalDate.now().plusDays(1),
                "09:00 AM - 12:00 PM"
        );

        order.addOrderItem(
                new ID2703125_OrderItem(
                        "ITEM-" + orderId,
                        product,
                        quantity
                )
        );

        return order;
    }

    // Test 1: Successfully place an order
    @Test
    void shouldPlaceOrderSuccessfully() {

        ID2703125_Order order = createOrder("ORD-001", 2);

        assertDoesNotThrow(
                () -> orderService.placeOrder(order)
        );

        assertEquals(1, orderService.getOrderCount());

        assertNotNull(
                orderService.getOrderById("ORD-001")
        );
    }

    // Test 2: Reject null order
    @Test
    void shouldRejectNullOrder() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        (ID2703125_Order) null
                )
        );

        assertEquals(0, orderService.getOrderCount());
    }

    // Test 3: Reject duplicate order ID
    @Test
    void shouldRejectDuplicateOrderId() {

        ID2703125_Order firstOrder =
                createOrder("ORD-003", 2);

        ID2703125_Order secondOrder =
                createOrder("ORD-003", 3);

        orderService.placeOrder(firstOrder);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(secondOrder)
        );

        assertEquals(1, orderService.getOrderCount());
    }

    // Test 4: Reject empty order
    @Test
    void shouldRejectEmptyOrder() {

        ID2703125_Order order = new ID2703125_Order(
                "ORD-004",
                customer,
                LocalDate.now().plusDays(1),
                "09:00 AM - 12:00 PM"
        );

        assertThrows(
                IllegalStateException.class,
                () -> orderService.placeOrder(order)
        );

        assertEquals(0, orderService.getOrderCount());
    }

    // Test 5: Reject out-of-stock product
    @Test
    void shouldRejectOutOfStockProduct() {

        product.updateStockStatus(
                ID2703125_StockStatus.OUT_OF_STOCK
        );

        ID2703125_Order order = createOrder("ORD-005", 1);

        assertThrows(
                IllegalStateException.class,
                () -> orderService.placeOrder(order)
        );

        assertEquals(0, orderService.getOrderCount());
        assertEquals(100, product.getStockQuantity());
    }

    // Test 6: Reject insufficient stock
    @Test
    void shouldRejectInsufficientStock() {

        product.updateStockQuantity(2);

        ID2703125_Order order = createOrder("ORD-006", 5);

        assertThrows(
                IllegalStateException.class,
                () -> orderService.placeOrder(order)
        );

        assertEquals(2, product.getStockQuantity());
        assertEquals(0, orderService.getOrderCount());
    }

    // Test 7: Deduct stock after placing order
    @Test
    void shouldDeductStockAfterOrderPlacement() {

        ID2703125_Order order = createOrder("ORD-007", 5);

        orderService.placeOrder(order);

        assertEquals(95, product.getStockQuantity());
        assertEquals(
                ID2703125_StockStatus.IN_STOCK,
                product.getStockStatus()
        );
    }

    // Test 8: Mark product out of stock when stock reaches zero
    @Test
    void shouldMarkProductOutOfStockWhenStockReachesZero() {

        product.updateStockQuantity(5);

        ID2703125_Order order = createOrder("ORD-008", 5);

        orderService.placeOrder(order);

        assertEquals(0, product.getStockQuantity());

        assertEquals(
                ID2703125_StockStatus.OUT_OF_STOCK,
                product.getStockStatus()
        );
    }

    // Test 9: Retrieve order by ID
    @Test
    void shouldRetrieveOrderById() {

        ID2703125_Order order = createOrder("ORD-009", 2);

        orderService.placeOrder(order);

        ID2703125_Order retrieved =
                orderService.getOrderById("ORD-009");

        assertEquals("ORD-009", retrieved.getOrderId());
        assertEquals(customer, retrieved.getCustomer());
    }

    // Test 10: Retrieve customer order history
    @Test
    void shouldRetrieveCustomerOrderHistory() {

        orderService.placeOrder(
                createOrder("ORD-010-A", 2)
        );

        orderService.placeOrder(
                createOrder("ORD-010-B", 3)
        );

        List<ID2703125_Order> history =
                orderService.getCustomerOrderHistory(customer);

        assertEquals(2, history.size());
    }

    // Test 11: Dispatch and deliver order
    @Test
    void shouldUpdateOrderStatusSuccessfully() {

        ID2703125_Order order = createOrder("ORD-011", 2);

        orderService.placeOrder(order);

        orderService.updateOrderStatus(
                "ORD-011",
                ID2703125_OrderStatus.OUT_FOR_DELIVERY
        );

        assertEquals(
                ID2703125_OrderStatus.OUT_FOR_DELIVERY,
                order.getOrderStatus()
        );

        orderService.updateOrderStatus(
                "ORD-011",
                ID2703125_OrderStatus.DELIVERED
        );

        assertEquals(
                ID2703125_OrderStatus.DELIVERED,
                order.getOrderStatus()
        );
    }

    // Test 12: Cancel order and restore stock
    @Test
    void shouldRestoreStockWhenOrderIsCancelled() {

        ID2703125_Order order = createOrder("ORD-012", 10);

        orderService.placeOrder(order);

        assertEquals(90, product.getStockQuantity());

        orderService.cancelOrder("ORD-012");

        assertEquals(100, product.getStockQuantity());

        assertEquals(
                ID2703125_OrderStatus.CANCELLED,
                order.getOrderStatus()
        );

        assertEquals(
                ID2703125_StockStatus.IN_STOCK,
                product.getStockStatus()
        );
    }

    // Test 13: Reject cancellation after dispatch
    @Test
    void shouldRejectCancellationAfterDispatch() {

        ID2703125_Order order = createOrder("ORD-013", 2);

        orderService.placeOrder(order);

        orderService.updateOrderStatus(
                "ORD-013",
                ID2703125_OrderStatus.OUT_FOR_DELIVERY
        );

        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrder("ORD-013")
        );

        assertEquals(98, product.getStockQuantity());

        assertEquals(
                ID2703125_OrderStatus.OUT_FOR_DELIVERY,
                order.getOrderStatus()
        );
    }
}
