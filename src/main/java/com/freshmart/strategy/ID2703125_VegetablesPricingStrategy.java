package com.freshmart.strategy;

import com.freshmart.enums.ID2703125_ProductCategory;
import java.math.BigDecimal;

public class ID2703125_VegetablesPricingStrategy
        implements ID2703125_PricingStrategy {

    @Override
    public ID2703125_ProductCategory getCategory() {
        return ID2703125_ProductCategory.VEGETABLES;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return new BigDecimal("300.00");
    }

    @Override
    public BigDecimal getDiscountRate() {
        return new BigDecimal("0.05");
    }

    @Override
    public BigDecimal getTaxRate() {
        return new BigDecimal("0.05");
    }

    @Override
    public BigDecimal calculateDiscount(
            BigDecimal categoryTotal,
            boolean discountEligible) {

        if (!discountEligible) {
            return BigDecimal.ZERO;
        }

        return categoryTotal.multiply(getDiscountRate());
    }

    @Override
    public BigDecimal calculateTax(BigDecimal taxableAmount) {
        return taxableAmount.multiply(getTaxRate());
    }
}
