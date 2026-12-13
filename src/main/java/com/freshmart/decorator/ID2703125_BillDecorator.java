package com.freshmart.decorator;

import java.math.BigDecimal;

public abstract class ID2703125_BillDecorator
        implements ID2703125_BillComponent {

    protected final ID2703125_BillComponent component;

    public ID2703125_BillDecorator(
            ID2703125_BillComponent component) {

        if (component == null) {
            throw new IllegalArgumentException(
                    "Bill component cannot be null."
            );
        }

        this.component = component;
    }

    @Override
    public BigDecimal getAmount() {
        return component.getAmount();
    }

    @Override
    public String getDescription() {
        return component.getDescription();
    }
}
