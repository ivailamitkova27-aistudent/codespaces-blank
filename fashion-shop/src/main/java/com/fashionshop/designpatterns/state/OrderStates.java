package com.fashionshop.designpatterns.state;

import com.fashionshop.model.OrderStatus;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Конкретните състояния на поръчката и достъп до тях по {@link OrderStatus}. */
public final class OrderStates {

    private OrderStates() {}

    /** Нова поръчка, чака потвърждение. */
    public static final class PendingState implements OrderState {
        public OrderStatus status() { return OrderStatus.PENDING; }
        public Set<OrderStatus> allowedTransitions() { return Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED); }
    }

    /** Потвърдена поръчка. */
    public static final class ConfirmedState implements OrderState {
        public OrderStatus status() { return OrderStatus.CONFIRMED; }
        public Set<OrderStatus> allowedTransitions() { return Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED); }
    }

    /** Изпратена поръчка - вече не може да се анулира. */
    public static final class ShippedState implements OrderState {
        public OrderStatus status() { return OrderStatus.SHIPPED; }
        public Set<OrderStatus> allowedTransitions() { return Set.of(OrderStatus.DELIVERED); }
    }

    /** Доставена поръчка - краен статус. */
    public static final class DeliveredState implements OrderState {
        public OrderStatus status() { return OrderStatus.DELIVERED; }
        public Set<OrderStatus> allowedTransitions() { return Set.of(); }
    }

    /** Анулирана поръчка - краен статус. */
    public static final class CancelledState implements OrderState {
        public OrderStatus status() { return OrderStatus.CANCELLED; }
        public Set<OrderStatus> allowedTransitions() { return Set.of(); }
    }

    private static final Map<OrderStatus, OrderState> STATES = new EnumMap<>(OrderStatus.class);

    static {
        STATES.put(OrderStatus.PENDING, new PendingState());
        STATES.put(OrderStatus.CONFIRMED, new ConfirmedState());
        STATES.put(OrderStatus.SHIPPED, new ShippedState());
        STATES.put(OrderStatus.DELIVERED, new DeliveredState());
        STATES.put(OrderStatus.CANCELLED, new CancelledState());
    }

    public static OrderState of(OrderStatus status) { return STATES.get(status); }
}
