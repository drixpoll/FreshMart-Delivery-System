package com.freshmart.state;

import com.freshmart.enums.ID2703125_OrderStatus;

public class ID2703125_OutForDeliveryState
        implements ID2703125_OrderState {

    @Override
    public ID2703125_OrderStatus getStatus() {
        return ID2703125_OrderStatus.OUT_FOR_DELIVERY;
    }

    @Override
    public void dispatch(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Order is already out for delivery."
        );
    }

    @Override
    public void deliver(ID2703125_OrderStateContext context) {
        context.setState(new ID2703125_DeliveredState());
    }

    @Override
    public void cancel(ID2703125_OrderStateContext context) {
        throw new IllegalStateException(
                "Cannot cancel an order that is out for delivery."
        );
    }
}
