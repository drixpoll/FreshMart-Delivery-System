package com.freshmart.strategy;

import com.freshmart.enums.ID2703125_ProductCategory;
import java.math.BigDecimal;

public class ID2703125_HouseholdPricingStrategy
        implements ID2703125_PricingStrategy {

    @Override
    public ID2703125_ProductCategory getCategory() {
        return ID2703125_ProductCategory.HOUSEHOLD_ESSENTIALS;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return new BigDecimal("500.00");
    }

    @Override
    public BigDecimal getDiscountRate() {
        return new BigDecimal("0.10");
    }

    @Override
    public BigDecimal getTaxRate() {
        return new BigDecimal("0.10");
    }

    @Override
    public BigDecimal calculateDiscount(
            BigDecimal categoryTotal, boolean discountEligible) {
        return discountEligible
                ? categoryTotal.multiply(getDiscountRate())
                : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateTax(BigDecimal taxableAmount) {
        return taxableAmount.multiply(getTaxRate());
    }
}

