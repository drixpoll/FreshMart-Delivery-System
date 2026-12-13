package com.freshmart.observer;

import com.freshmart.enums.ID2703125_OrderStatus;

public interface ID2703125_OrderStatusObserver {

    void update(
            String orderId,
            ID2703125_OrderStatus oldStatus,
            ID2703125_OrderStatus newStatus
    );
}
