package com.fashionshop.designpatterns.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ШАБЛОН: Adapter (структурен).
 * Прилага нашия интерфейс {@link PaymentGateway} върху несъвместимия
 * {@link ExternalCardGateway}: превръща BigDecimal в стотинки и числовите кодове в обект.
 */
public class CardGatewayAdapter implements PaymentGateway {

    private final ExternalCardGateway external;

    public CardGatewayAdapter(ExternalCardGateway external) { this.external = external; }

    @Override
    public GatewayResponse charge(CardDetails card, BigDecimal amount) {
        long cents = amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        int code = external.authorize(card.number(), card.expiry(), card.cvv(), cents);
        return switch (code) {
            case 0 -> new GatewayResponse(true, external.getLastTransactionId(), "Плащането е одобрено.");
            case 1 -> new GatewayResponse(false, null, "Картата е отказана от банката.");
            case 2 -> new GatewayResponse(false, null, "Невалидна сума за плащане.");
            default -> new GatewayResponse(false, null, "Неизвестна грешка при плащането (код " + code + ").");
        };
    }
}
