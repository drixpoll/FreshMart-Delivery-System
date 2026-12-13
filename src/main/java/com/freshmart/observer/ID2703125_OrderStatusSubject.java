package com.freshmart.observer;

import com.freshmart.enums.ID2703125_OrderStatus;

import java.util.ArrayList;
import java.util.List;

public class ID2703125_OrderStatusSubject {

    private final List<ID2703125_OrderStatusObserver> observers =
            new ArrayList<>();

    public void addObserver(
            ID2703125_OrderStatusObserver observer) {

        if (observer == null) {
            throw new IllegalArgumentException(
                    "Observer cannot be null."
            );
        }

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(
            ID2703125_OrderStatusObserver observer) {

        observers.remove(observer);
    }

    public void notifyObservers(
            String orderId,
            ID2703125_OrderStatus oldStatus,
            ID2703125_OrderStatus newStatus) {

        if (oldStatus == newStatus) {
            return;
        }

        for (ID2703125_OrderStatusObserver observer :
                new ArrayList<>(observers)) {

            observer.update(orderId, oldStatus, newStatus);
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
