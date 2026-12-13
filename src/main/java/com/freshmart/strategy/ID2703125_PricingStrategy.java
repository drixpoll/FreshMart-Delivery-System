package com.freshmart.strategy;

import com.freshmart.enums.ID2703125_ProductCategory;
import java.math.BigDecimal;

public interface ID2703125_PricingStrategy {

    ID2703125_ProductCategory getCategory();

    BigDecimal getDeliveryFee();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();

    BigDecimal calculateDiscount(
            BigDecimal categoryTotal,
            boolean discountEligible
    );

    BigDecimal calculateTax(BigDecimal taxableAmount);
}
