package com.fashionshop.designpatterns.decorator;

import java.math.BigDecimal;

/** Добавя такса за доставка; доставката е безплатна над определена стойност. */
public class ShippingFeeDecorator extends PriceDecorator {

    public static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("100.00");
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("5.99");

    public ShippingFeeDecorator(PriceComponent wrapped) { super(wrapped); }

    private BigDecimal fee() {
        return wrapped.price().compareTo(FREE_SHIPPING_FROM) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;
    }

    @Override public BigDecimal price() { return wrapped.price().add(fee()); }

    @Override
    public String description() {
        return wrapped.description() + " + " + (fee().signum() == 0 ? "безплатна доставка" : "доставка " + SHIPPING_FEE + " лв.");
    }
}
