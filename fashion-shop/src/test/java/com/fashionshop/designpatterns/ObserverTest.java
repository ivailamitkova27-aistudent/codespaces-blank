package com.fashionshop.designpatterns;

import static org.junit.jupiter.api.Assertions.*;

import com.fashionshop.designpatterns.observer.*;
import com.fashionshop.model.OrderStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ObserverTest {

    private static OrderStatusEvent event(OrderStatus to) {
        return new OrderStatusEvent(1L, 7L, OrderStatus.PENDING, to, LocalDateTime.now());
    }

    @Test
    @DisplayName("Всички регистрирани наблюдатели получават събитието")
    void allListenersNotified() {
        List<OrderStatusEvent> a = new ArrayList<>();
        List<OrderStatusEvent> b = new ArrayList<>();
        OrderEventPublisher publisher = new OrderEventPublisher(List.of(a::add, b::add));
        publisher.publish(event(OrderStatus.CONFIRMED));
        assertEquals(1, a.size());
        assertEquals(1, b.size());
        assertEquals(OrderStatus.CONFIRMED, a.get(0).newStatus());
    }

    @Test
    @DisplayName("Наблюдател може да бъде добавен и премахнат динамично")
    void registerAndUnregister() {
        List<OrderStatusEvent> received = new ArrayList<>();
        OrderStatusListener l = received::add;
        OrderEventPublisher publisher = new OrderEventPublisher(List.of());
        publisher.register(l);
        publisher.publish(event(OrderStatus.SHIPPED));
        publisher.unregister(l);
        publisher.publish(event(OrderStatus.DELIVERED));
        assertEquals(1, received.size());
        assertEquals(0, publisher.listenerCount());
    }
}
