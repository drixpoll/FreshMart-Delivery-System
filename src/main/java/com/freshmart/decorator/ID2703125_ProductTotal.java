package com.freshmart.decorator;

import java.math.BigDecimal;

public class ID2703125_ProductTotal
        implements ID2703125_BillComponent {

    private final BigDecimal productTotal;

    public ID2703125_ProductTotal(BigDecimal productTotal) {

        if (productTotal == null || productTotal.signum() < 0) {
            throw new IllegalArgumentException(
                    "Product total cannot be negative or null."
            );
        }

        this.productTotal = productTotal;
    }

    @Override
    public BigDecimal getAmount() {
        return productTotal;
    }

    @Override
    public String getDescription() {
        return "Product Total";
    }
}
