package com.fashionshop.designpatterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Процентна отстъпка върху цялата междинна стойност. */
public class PercentageDiscountStrategy implements DiscountStrategy {

    private final BigDecimal percent;

    public PercentageDiscountStrategy(BigDecimal percent) {
        if (percent == null || percent.signum() <= 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Процентът трябва да е между 0 и 100.");
        }
        this.percent = percent;
    }

    @Override
    public BigDecimal calculate(BigDecimal subtotal) {
        return subtotal.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() { return percent.stripTrailingZeros().toPlainString() + "% отстъпка"; }
}
