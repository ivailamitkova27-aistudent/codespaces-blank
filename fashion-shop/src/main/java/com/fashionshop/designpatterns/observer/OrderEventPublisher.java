package com.fashionshop.designpatterns.observer;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ШАБЛОН: Observer (поведенчески) - субектът (Subject).
 * Spring инжектира всички бийнове, имплементиращи {@link OrderStatusListener};
 * нови наблюдатели могат да се добавят и динамично чрез {@link #register}.
 */
@Component
public class OrderEventPublisher {

    private final List<OrderStatusListener> listeners = new CopyOnWriteArrayList<>();

    public OrderEventPublisher(List<OrderStatusListener> initialListeners) {
        this.listeners.addAll(initialListeners);
    }

    public void register(OrderStatusListener listener) { listeners.add(listener); }

    public void unregister(OrderStatusListener listener) { listeners.remove(listener); }

    public void publish(OrderStatusEvent event) {
        for (OrderStatusListener l : listeners) {
            l.onStatusChanged(event);
        }
    }

    public int listenerCount() { return listeners.size(); }
}
