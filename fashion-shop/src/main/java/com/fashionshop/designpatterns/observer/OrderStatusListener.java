package com.fashionshop.designpatterns.observer;

/** Наблюдател (Observer), който реагира на промяна на статус на поръчка. */
public interface OrderStatusListener {
    void onStatusChanged(OrderStatusEvent event);
}
