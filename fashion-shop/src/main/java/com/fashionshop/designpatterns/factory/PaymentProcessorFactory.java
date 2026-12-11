package com.fashionshop.designpatterns.factory;

import com.fashionshop.designpatterns.adapter.CardGatewayAdapter;
import com.fashionshop.designpatterns.adapter.ExternalCardGateway;
import com.fashionshop.model.PaymentMethod;

/**
 * ШАБЛОН: Factory Method (пораждащ).
 * Централизира създаването на подходящия {@link PaymentProcessor} според избрания метод,
 * така че клиентският код (CheckoutFacade) не зависи от конкретните класове.
 */
public final class PaymentProcessorFactory {

    private PaymentProcessorFactory() {}

    public static PaymentProcessor create(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Не е избран метод на плащане.");
        }
        return switch (method) {
            case CARD -> new CardPaymentProcessor(new CardGatewayAdapter(new ExternalCardGateway()));
            case CASH_ON_DELIVERY -> new CashOnDeliveryProcessor();
        };
    }
}
