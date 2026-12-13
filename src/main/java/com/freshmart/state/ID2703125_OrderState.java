package com.freshmart.state;

import com.freshmart.enums.ID2703125_OrderStatus;

public interface ID2703125_OrderState {

    ID2703125_OrderStatus getStatus();

    void dispatch(ID2703125_OrderStateContext context);

    void deliver(ID2703125_OrderStateContext context);

    void cancel(ID2703125_OrderStateContext context);
}
