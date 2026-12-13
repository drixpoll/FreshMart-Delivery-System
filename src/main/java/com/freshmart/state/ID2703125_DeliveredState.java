package com.freshmart.state;

import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_DeliveredState implements ID2703125_OrderState {

    @Override
    public ID2703125_OrderStatus getStatus() {
        return ID2703125_OrderStatus.DELIVERED;
    }

    @Override
    public void dispatch(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Delivered orders cannot be dispatched again."
        );
    }

    @Override
    public void deliver(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Order has already been delivered."
        );
    }

    @Override
    public void cancel(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Delivered orders cannot be cancelled."
        );
    }
}
