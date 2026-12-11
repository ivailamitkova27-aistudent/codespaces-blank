package com.fashionshop.designpatterns.state;

import com.fashionshop.model.OrderStatus;
import java.util.Set;

/**
 * ШАБЛОН: State (поведенчески).
 * Всяко състояние на поръчката знае към кои състояния може да премине.
 */
public interface OrderState {

    OrderStatus status();

    Set<OrderStatus> allowedTransitions();

    default boolean canTransitionTo(OrderStatus target) { return allowedTransitions().contains(target); }

    /** Анулирането е допустимо само ако CANCELLED е сред разрешените преходи. */
    default boolean canCancel() { return canTransitionTo(OrderStatus.CANCELLED); }
}
