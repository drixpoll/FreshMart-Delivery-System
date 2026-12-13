
package com.freshmart.decorator;

import java.math.BigDecimal;

public class ID2703125_DeliveryFeeDecorator
        extends ID2703125_BillDecorator {

    private final BigDecimal deliveryFee;

    public ID2703125_DeliveryFeeDecorator(
            ID2703125_BillComponent component,
            BigDecimal deliveryFee) {

        super(component);

        if (deliveryFee == null || deliveryFee.signum() < 0) {
            throw new IllegalArgumentException(
                    "Delivery fee cannot be negative or null."
            );
        }

        this.deliveryFee = deliveryFee;
    }

    @Override
    public BigDecimal getAmount() {
        return super.getAmount().add(deliveryFee);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Delivery Fee";
    }
}
