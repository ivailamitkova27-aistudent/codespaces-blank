package com.fashionshop.designpatterns.observer;

import com.fashionshop.model.OrderStatus;
import java.time.LocalDateTime;

/** Събитие "промяна на статус на поръчка". oldStatus е null при току-що създадена поръчка. */
public record OrderStatusEvent(Long orderId, Long customerId, OrderStatus oldStatus,
                               OrderStatus newStatus, LocalDateTime occurredAt) {}
