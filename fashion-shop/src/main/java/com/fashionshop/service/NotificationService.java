package com.fashionshop.service;

import com.fashionshop.designpatterns.observer.OrderStatusEvent;
import com.fashionshop.designpatterns.observer.OrderStatusListener;
import com.fashionshop.model.Customer;
import com.fashionshop.model.Notification;
import com.fashionshop.repository.CustomerRepository;
import com.fashionshop.repository.NotificationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Наблюдател (Observer): записва известие в базата при всяка промяна на статус на поръчка.
 * Симулира уведомяване на клиента в приложението.
 */
@Service
@Transactional
public class NotificationService implements OrderStatusListener {

    private final NotificationRepository notifications;
    private final CustomerRepository customers;

    public NotificationService(NotificationRepository notifications, CustomerRepository customers) {
        this.notifications = notifications;
        this.customers = customers;
    }

    @Override
    public void onStatusChanged(OrderStatusEvent e) {
        Customer c = customers.findById(e.customerId()).orElse(null);
        if (c == null) return;
        String text = e.oldStatus() == null
                ? "Поръчка №" + e.orderId() + " е приета. Статус: " + e.newStatus().getLabel() + "."
                : "Статусът на поръчка №" + e.orderId() + " се промени: "
                  + e.oldStatus().getLabel() + " → " + e.newStatus().getLabel() + ".";
        notifications.save(new Notification(c, text));
    }

    @Transactional(readOnly = true)
    public List<Notification> forCustomer(Long customerId) {
        return notifications.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long customerId) { return notifications.countByCustomerIdAndReadFalse(customerId); }

    public void markAllRead(Long customerId) {
        notifications.findByCustomerIdAndReadFalse(customerId).forEach(n -> n.setRead(true));
    }
}
