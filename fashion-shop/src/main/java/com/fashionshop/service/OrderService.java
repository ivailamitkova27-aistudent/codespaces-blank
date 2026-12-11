package com.fashionshop.service;

import com.fashionshop.designpatterns.observer.OrderEventPublisher;
import com.fashionshop.designpatterns.observer.OrderStatusEvent;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.*;
import com.fashionshop.repository.OrderRepository;
import com.fashionshop.repository.PaymentRepository;
import com.fashionshop.repository.ShipmentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Преглед, проследяване, смяна на статус и анулиране на поръчки. */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final ShipmentRepository shipments;
    private final OrderEventPublisher publisher;

    public OrderService(OrderRepository orders, PaymentRepository payments,
                        ShipmentRepository shipments, OrderEventPublisher publisher) {
        this.orders = orders;
        this.payments = payments;
        this.shipments = shipments;
        this.publisher = publisher;
    }

    @Transactional(readOnly = true)
    public List<Order> history(Long customerId) { return orders.findByCustomerIdOrderByCreatedAtDesc(customerId); }

    @Transactional(readOnly = true)
    public List<Order> all() { return orders.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public Order getForCustomer(Long orderId, Long customerId) {
        return orders.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new BusinessException("Поръчката не е намерена."));
    }

    @Transactional(readOnly = true)
    public Order get(Long orderId) {
        return orders.findById(orderId).orElseThrow(() -> new BusinessException("Поръчката не е намерена."));
    }

    /** Анулиране от клиент - само при допустим статус (PENDING / CONFIRMED). */
    public Order cancel(Long orderId, Long customerId) {
        Order order = getForCustomer(orderId, customerId);
        if (!order.canBeCancelled()) {
            throw new BusinessException("Поръчка със статус \"" + order.getStatus().getLabel() + "\" не може да бъде анулирана.");
        }
        return changeStatus(orderId, OrderStatus.CANCELLED);
    }

    /** Смяна на статус (администратор). Синхронизира плащането и доставката и известява наблюдателите. */
    public Order changeStatus(Long orderId, OrderStatus target) {
        Order order = get(orderId);
        OrderStatus old = order.getStatus();
        try {
            order.transitionTo(target);          // State pattern - валидира прехода
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }

        Payment payment = payments.findByOrderId(orderId).orElse(null);
        Shipment shipment = shipments.findByOrderId(orderId).orElse(null);

        switch (target) {
            case SHIPPED -> {
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.SHIPPED);
                    shipment.setShippedAt(LocalDateTime.now());
                    shipment.setTrackingNumber("BG" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
                }
            }
            case DELIVERED -> {
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.DELIVERED);
                    shipment.setDeliveredAt(LocalDateTime.now());
                }
                if (payment != null && payment.getMethod() == PaymentMethod.CASH_ON_DELIVERY) {
                    payment.setStatus(PaymentStatus.PAID);
                    payment.setPaidAt(LocalDateTime.now());
                }
            }
            case CANCELLED -> {
                // Връщане на наличностите
                for (OrderItem item : order.getItems()) {
                    item.getInventory().increase(item.getQuantity());
                }
                if (shipment != null) shipment.setStatus(ShipmentStatus.CANCELLED);
                if (payment != null) {
                    payment.setStatus(payment.getStatus() == PaymentStatus.PAID
                            ? PaymentStatus.REFUNDED : PaymentStatus.FAILED);
                }
            }
            default -> { }
        }

        orders.save(order);
        publisher.publish(new OrderStatusEvent(order.getId(), order.getCustomer().getId(), old, target, LocalDateTime.now()));
        return order;
    }
}
