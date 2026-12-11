package com.fashionshop.designpatterns.strategy;

import com.fashionshop.model.DiscountType;
import java.math.BigDecimal;

/** Избира подходящата стратегия според типа на отстъпката, записан в базата данни. */
public final class DiscountStrategyFactory {

    private DiscountStrategyFactory() {}

    public static DiscountStrategy create(DiscountType type, BigDecimal value, BigDecimal minOrderAmount) {
        return switch (type) {
            case PERCENT -> new PercentageDiscountStrategy(value);
            case FIXED -> new FixedAmountDiscountStrategy(value);
            case THRESHOLD -> new ThresholdDiscountStrategy(minOrderAmount, value);
        };
    }
}
