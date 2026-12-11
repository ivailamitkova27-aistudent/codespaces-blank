package com.fashionshop.designpatterns.decorator;

import java.math.BigDecimal;

/** Компонент (Component) в шаблона Decorator: цена с описание на съставките ѝ. */
public interface PriceComponent {
    BigDecimal price();
    String description();
}
