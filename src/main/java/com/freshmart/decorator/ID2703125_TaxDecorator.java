package com.freshmart.decorator;

import java.math.BigDecimal;

public class ID2703125_TaxDecorator
        extends ID2703125_BillDecorator {

    private final BigDecimal taxAmount;

    public ID2703125_TaxDecorator(
            ID2703125_BillComponent component,
            BigDecimal taxAmount) {

        super(component);

        if (taxAmount == null || taxAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Tax amount cannot be negative or null."
            );
        }

        this.taxAmount = taxAmount;
    }

    @Override
    public BigDecimal getAmount() {
        return super.getAmount().add(taxAmount);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Tax";
    }
}
