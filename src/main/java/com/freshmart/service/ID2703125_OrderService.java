package com.freshmart.service;

import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.builder.ID2703125_OrderBuilder;

import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.enums.ID2703125_OrderStatus;

import com.freshmart.repository.ID2703125_OrderRepository;

import com.freshmart.state.ID2703125_OrderStateContext;

import com.freshmart.observer.ID2703125_OrderStatusSubject;
import com.freshmart.observer.ID2703125_CustomerOrderObserver;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ID2703125_OrderService {

    private final ID2703125_OrderRepository orderRepository;
    private final ID2703125_Inventory inventory;

    // State contexts for each order
    private final Map<String, ID2703125_OrderStateContext>
            stateContexts = new ConcurrentHashMap<>();

    // Observer subjects for each order
    private final Map<String, ID2703125_OrderStatusSubject>
            statusSubjects = new ConcurrentHashMap<>();

    // Constructor injection
    public ID2703125_OrderService(
            ID2703125_OrderRepository orderRepository,
            ID2703125_Inventory inventory) {

        if (orderRepository == null || inventory == null) {
            throw new IllegalArgumentException(
                    "Repository and inventory are required."
            );
        }

        this.orderRepository = orderRepository;
        this.inventory = inventory;
    }

    public void placeOrder(ID2703125_OrderBuilder builder) {

        if (builder == null) {
            throw new IllegalArgumentException(
                    "Order builder cannot be null."
            );
        }

        ID2703125_Order order = builder.build();

        placeOrder(order);
    }

    // Place a new order
    public void placeOrder(ID2703125_Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        if (orderRepository.existsById(order.getOrderId())) {
            throw new IllegalArgumentException(
                    "Order ID already exists."
            );
        }

        order.validateOrder();

        // Create State Context before saving
        ID2703125_OrderStateContext context =
                new ID2703125_OrderStateContext(order);

        // Register customer as observer
        ID2703125_OrderStatusSubject subject =
                new ID2703125_OrderStatusSubject();

        subject.addObserver(
                new ID2703125_CustomerOrderObserver(
                        order.getCustomer()
                )
        );

        // Reduce stock
        for (ID2703125_OrderItem item : order.getOrderItems()) {

            ID2703125_Product product = item.getProduct();

            int remainingStock =
                    product.getStockQuantity() - item.getQuantity();

            inventory.updateStockQuantity(
                    product.getProductId(),
                    remainingStock
            );

            if (remainingStock == 0) {
                inventory.updateStockStatus(
                        product.getProductId(),
                        ID2703125_StockStatus.OUT_OF_STOCK
                );
            }
        }

        // Save order and register pattern contexts
        orderRepository.save(order);

        stateContexts.put(order.getOrderId(), context);
        statusSubjects.put(order.getOrderId(), subject);

        // Notify customer that order has been placed
        subject.notifyObservers(
                order.getOrderId(),
                null,
                ID2703125_OrderStatus.PLACED
        );
    }

    // Find order by ID
    public ID2703125_Order getOrderById(String orderId) {

        ID2703125_Order order =
                orderRepository.findById(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found."
            );
        }

        return order;
    }

    // Get all orders
    public List<ID2703125_Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get customer order history
    public List<ID2703125_Order> getCustomerOrderHistory(
            ID2703125_Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer is required."
            );
        }

        return orderRepository.findByCustomer(customer);
    }

    // Get State Context
    private ID2703125_OrderStateContext getStateContext(
            String orderId) {

        ID2703125_OrderStateContext context =
                stateContexts.get(orderId);

        if (context == null) {
            throw new IllegalStateException(
                    "State context not found for order: " + orderId
            );
        }

        return context;
    }

    // Change order status through State Pattern
    public void updateOrderStatus(
            String orderId,
            ID2703125_OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status is required."
            );
        }

        ID2703125_Order order = getOrderById(orderId);

        ID2703125_OrderStateContext context =
                getStateContext(orderId);

        ID2703125_OrderStatus oldStatus = context.getStatus();

        switch (newStatus) {

            case OUT_FOR_DELIVERY:
                context.dispatch();
                break;

            case DELIVERED:
                context.deliver();
                break;

            case CANCELLED:
                cancelOrder(orderId);
                return;

            case PLACED:
                throw new IllegalArgumentException(
                        "An existing order cannot return to PLACED."
                );
        }

        // Notify observers after successful transition
        ID2703125_OrderStatusSubject subject =
                statusSubjects.get(orderId);

        if (subject != null) {
            subject.notifyObservers(
                    orderId,
                    oldStatus,
                    context.getStatus()
            );
        }
    }

    // Cancel an order
    public void cancelOrder(String orderId) {

        ID2703125_Order order = getOrderById(orderId);

        ID2703125_OrderStateContext context =
                getStateContext(orderId);

        ID2703125_OrderStatus oldStatus = context.getStatus();

        // State Pattern validates cancellation
        context.cancel();

        // Restore stock
        for (ID2703125_OrderItem item : order.getOrderItems()) {

            ID2703125_Product product = item.getProduct();

            int restoredStock =
                    product.getStockQuantity() + item.getQuantity();

            inventory.updateStockQuantity(
                    product.getProductId(),
                    restoredStock
            );

            if (product.getStockStatus() ==
                    ID2703125_StockStatus.OUT_OF_STOCK) {

                inventory.updateStockStatus(
                        product.getProductId(),
                        ID2703125_StockStatus.IN_STOCK
                );
            }
        }

        // Notify customer
        ID2703125_OrderStatusSubject subject =
                statusSubjects.get(orderId);

        if (subject != null) {
            subject.notifyObservers(
                    orderId,
                    oldStatus,
                    context.getStatus()
            );
        }
    }

    // Total order count
    public int getOrderCount() {
        return orderRepository.count();
    }

    // Register an additional observer
    public void addOrderObserver(
            String orderId,
            com.freshmart.observer.ID2703125_OrderStatusObserver observer) {

        getOrderById(orderId);

        ID2703125_OrderStatusSubject subject =
                statusSubjects.get(orderId);

        if (subject == null) {
            throw new IllegalStateException(
                    "Order notification subject not found."
            );
        }

        subject.addObserver(observer);
    }

    // Remove an observer
    public void removeOrderObserver(
            String orderId,
            com.freshmart.observer.ID2703125_OrderStatusObserver observer) {

        ID2703125_OrderStatusSubject subject =
                statusSubjects.get(orderId);

        if (subject != null) {
            subject.removeObserver(observer);
        }
    }
}
