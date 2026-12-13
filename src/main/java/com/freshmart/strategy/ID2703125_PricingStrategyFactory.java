package com.freshmart.strategy;

import com.freshmart.enums.ID2703125_ProductCategory;

public class ID2703125_PricingStrategyFactory {

    public static ID2703125_PricingStrategy getStrategy(
            ID2703125_ProductCategory category) {

        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category cannot be null."
            );
        }

        return switch (category) {
            case VEGETABLES ->
                    new ID2703125_VegetablesPricingStrategy();

            case FRUITS ->
                    new ID2703125_FruitsPricingStrategy();

            case DAIRY ->
                    new ID2703125_DairyPricingStrategy();

            case HOUSEHOLD_ESSENTIALS ->
                    new ID2703125_HouseholdPricingStrategy();
        };
    }
}
