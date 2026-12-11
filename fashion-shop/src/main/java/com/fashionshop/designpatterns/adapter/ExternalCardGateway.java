package com.fashionshop.designpatterns.adapter;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Симулация на "външна" (legacy) платежна библиотека със собствен, несъвместим интерфейс:
 * приема сума в стотинки и връща числов код. Не е част от нашия домейн и не се променя.
 * Кодове: 0 = одобрено, 1 = отказано, 2 = невалидна сума.
 */
public class ExternalCardGateway {

    private static final AtomicLong COUNTER = new AtomicLong(1000);
    private String lastTransactionId;

    public int authorize(String cardNo, String expiry, String cvv, long amountInCents) {
        if (amountInCents <= 0) return 2;
        // Тестово правило: карти, завършващи на 0000, се отказват.
        if (cardNo.endsWith("0000")) return 1;
        lastTransactionId = "TX-" + COUNTER.incrementAndGet();
        return 0;
    }

    public String getLastTransactionId() { return lastTransactionId; }
}
