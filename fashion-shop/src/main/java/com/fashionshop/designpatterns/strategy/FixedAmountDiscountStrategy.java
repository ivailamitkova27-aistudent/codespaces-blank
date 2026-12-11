package com.fashionshop.designpatterns.strategy;

import java.math.BigDecimal;

/** Фиксирана сума отстъпка; никога не надвишава стойността на поръчката. */
public class FixedAmountDiscountStrategy implements DiscountStrategy {

    private final BigDecimal amount;

    public FixedAmountDiscountStrategy(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумата на отстъпката трябва да е положителна.");
        }
        this.amount = amount;
    }

    @Override
    public BigDecimal calculate(BigDecimal subtotal) {
        return amount.min(subtotal).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    @Override
    public String describe() { return amount.setScale(2, java.math.RoundingMode.HALF_UP) + " лв. отстъпка"; }
}
