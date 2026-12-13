package com.freshmart.state;

import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_PlacedState implements ID2703125_OrderState {

    @Override
    public ID2703125_OrderStatus getStatus() {
        return ID2703125_OrderStatus.PLACED;
    }

    @Override
    public void dispatch(ID2703125_OrderStateContext context) {
        context.setState(new ID2703125_OutForDeliveryState());
    }

    @Override
    public void deliver(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "An order must be dispatched before delivery."
        );
    }

    @Override
    public void cancel(ID2703125_OrderStateContext context) {
        context.setState(new ID2703125_CancelledState());
    }
}
