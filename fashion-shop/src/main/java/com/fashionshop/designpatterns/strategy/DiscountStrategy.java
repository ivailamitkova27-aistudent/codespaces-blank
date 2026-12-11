package com.fashionshop.designpatterns.strategy;

import java.math.BigDecimal;

/**
 * ШАБЛОН: Strategy (поведенчески).
 * Общ интерфейс за алгоритмите за изчисляване на отстъпка.
 */
public interface DiscountStrategy {

    /** Връща сумата на отстъпката за дадена междинна стойност (никога повече от нея). */
    BigDecimal calculate(BigDecimal subtotal);

    /** Кратко текстово описание на правилото. */
    String describe();
}
