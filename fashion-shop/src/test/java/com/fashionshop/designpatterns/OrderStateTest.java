package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.state.OrderStates;
import com.fashionshop.model.Order;
import com.fashionshop.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderStateTest {

    @Test
    @DisplayName("Нормален жизнен цикъл: PENDING -> CONFIRMED -> SHIPPED -> DELIVERED")
    void happyPath() {
        Order o = new Order();
        o.transitionTo(OrderStatus.CONFIRMED);
        o.transitionTo(OrderStatus.SHIPPED);
        o.transitionTo(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, o.getStatus());
    }

    @Test
    @DisplayName("Не може да се прескача статус (PENDING -> SHIPPED)")
    void skippingNotAllowed() {
        Order o = new Order();
        assertThrows(IllegalStateException.class, () -> o.transitionTo(OrderStatus.SHIPPED));
        assertEquals(OrderStatus.PENDING, o.getStatus());
    }

    @Test
    @DisplayName("Анулиране е допустимо само в PENDING и CONFIRMED")
    void cancellationRules() {
        assertTrue(OrderStates.of(OrderStatus.PENDING).canCancel());
        assertTrue(OrderStates.of(OrderStatus.CONFIRMED).canCancel());
        assertFalse(OrderStates.of(OrderStatus.SHIPPED).canCancel());
        assertFalse(OrderStates.of(OrderStatus.DELIVERED).canCancel());
        assertFalse(OrderStates.of(OrderStatus.CANCELLED).canCancel());
    }

    @Test
    @DisplayName("Изпратена поръчка не може да бъде анулирана")
    void shippedCannotBeCancelled() {
        Order o = new Order();
        o.transitionTo(OrderStatus.CONFIRMED);
        o.transitionTo(OrderStatus.SHIPPED);
        assertFalse(o.canBeCancelled());
        assertThrows(IllegalStateException.class, () -> o.transitionTo(OrderStatus.CANCELLED));
    }

    @Test
    @DisplayName("Крайните статуси нямат допустими преходи")
    void terminalStates() {
        assertTrue(OrderStates.of(OrderStatus.DELIVERED).allowedTransitions().isEmpty());
        assertTrue(OrderStates.of(OrderStatus.CANCELLED).allowedTransitions().isEmpty());
    }
}
