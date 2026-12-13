package com.freshmart.decorator;

import java.math.BigDecimal;

public class ID2703125_DiscountDecorator
        extends ID2703125_BillDecorator {

    private final BigDecimal discountAmount;

    public ID2703125_DiscountDecorator(
            ID2703125_BillComponent component,
            BigDecimal discountAmount) {

        super(component);

        if (discountAmount == null
                || discountAmount.signum() < 0
                || discountAmount.compareTo(component.getAmount()) > 0) {

            throw new IllegalArgumentException(
                    "Invalid discount amount."
            );
        }

        this.discountAmount = discountAmount;
    }

    @Override
    public BigDecimal getAmount() {
        return super.getAmount().subtract(discountAmount);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " - Discount";
    }
}
