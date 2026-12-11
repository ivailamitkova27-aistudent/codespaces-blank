package com.fashionshop.designpatterns.decorator;

import java.math.BigDecimal;

/** Добавя такса за подаръчна опаковка (по избор на клиента). */
public class GiftWrapDecorator extends PriceDecorator {

    public static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("3.00");

    public GiftWrapDecorator(PriceComponent wrapped) { super(wrapped); }

    @Override public BigDecimal price() { return wrapped.price().add(GIFT_WRAP_FEE); }

    @Override public String description() { return wrapped.description() + " + подаръчна опаковка " + GIFT_WRAP_FEE + " лв."; }
}
