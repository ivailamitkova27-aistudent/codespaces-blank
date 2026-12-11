package com.fashionshop.designpatterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Конкретен компонент: основна сума (стойност на артикулите след отстъпка). */
public class BasePrice implements PriceComponent {

    private final BigDecimal amount;
    private final String description;

    public BasePrice(BigDecimal amount, String description) {
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.description = description;
    }

    @Override public BigDecimal price() { return amount; }
    @Override public String description() { return description; }
}
