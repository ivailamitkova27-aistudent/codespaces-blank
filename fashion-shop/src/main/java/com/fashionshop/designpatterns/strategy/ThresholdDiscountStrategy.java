package com.fashionshop.designpatterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Процентна отстъпка, която се прилага само ако поръчката достигне минимална стойност. */
public class ThresholdDiscountStrategy implements DiscountStrategy {

    private final BigDecimal minAmount;
    private final BigDecimal percent;

    public ThresholdDiscountStrategy(BigDecimal minAmount, BigDecimal percent) {
        if (minAmount == null || minAmount.signum() <= 0) {
            throw new IllegalArgumentException("Минималната стойност трябва да е положителна.");
        }
        if (percent == null || percent.signum() <= 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Процентът трябва да е между 0 и 100.");
        }
        this.minAmount = minAmount;
        this.percent = percent;
    }

    @Override
    public BigDecimal calculate(BigDecimal subtotal) {
        if (subtotal.compareTo(minAmount) < 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return subtotal.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return percent.stripTrailingZeros().toPlainString() + "% при поръчка над "
                + minAmount.setScale(2, RoundingMode.HALF_UP) + " лв.";
    }
}
