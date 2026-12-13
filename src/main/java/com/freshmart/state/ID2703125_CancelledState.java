package com.freshmart.state;

import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_CancelledState implements ID2703125_OrderState {

    @Override
    public ID2703125_OrderStatus getStatus() {
        return ID2703125_OrderStatus.CANCELLED;
    }

    @Override
    public void dispatch(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Cancelled orders cannot be dispatched."
        );
    }

    @Override
    public void deliver(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Cancelled orders cannot be delivered."
        );
    }

    @Override
    public void cancel(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Order is already cancelled."
        );
    }
}
