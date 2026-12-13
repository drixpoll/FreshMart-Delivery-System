package com.freshmart.state;

import com.freshmart.model.ID2703125_Order;
import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_OrderStateContext {

    private final ID2703125_Order order;
    private ID2703125_OrderState currentState;

    public ID2703125_OrderStateContext(ID2703125_Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        this.order = order;

        if (order.getOrderStatus() != ID2703125_OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "State context must be initialized with a PLACED order."
            );
        }

        this.currentState = new ID2703125_PlacedState();
    }

    public ID2703125_Order getOrder() {
        return order;
    }

    public ID2703125_OrderState getCurrentState() {
        return currentState;
    }

    public ID2703125_OrderStatus getStatus() {
        return currentState.getStatus();
    }

    public void setState(ID2703125_OrderState newState) {

        if (newState == null) {
            throw new IllegalArgumentException(
                    "New state cannot be null."
            );
        }

        order.updateOrderStatus(newState.getStatus());
        currentState = newState;
    }

    public void dispatch() {
        currentState.dispatch(this);
    }

    public void deliver() {
        currentState.deliver(this);
    }

    public void cancel() {
        currentState.cancel(this);
    }
}
