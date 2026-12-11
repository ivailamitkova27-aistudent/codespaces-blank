package com.fashionshop.designpatterns.observer;

import org.springframework.stereotype.Component;

/** Втори наблюдател: симулира изпращане на имейл (записва ред в конзолата). */
@Component
public class EmailSimulationListener implements OrderStatusListener {

    private static final System.Logger LOG = System.getLogger(EmailSimulationListener.class.getName());

    @Override
    public void onStatusChanged(OrderStatusEvent e) {
        LOG.log(System.Logger.Level.INFO, "[EMAIL SIMULATION] До клиент #{0}: поръчка #{1} -> {2}",
                e.customerId(), e.orderId(), e.newStatus().getLabel());
    }
}
