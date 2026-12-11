package com.fashionshop.designpatterns.factory;

import com.fashionshop.designpatterns.adapter.PaymentGateway;
import com.fashionshop.designpatterns.adapter.PaymentGateway.CardDetails;
import com.fashionshop.designpatterns.adapter.PaymentGateway.GatewayResponse;
import com.fashionshop.model.PaymentMethod;
import com.fashionshop.model.PaymentStatus;

/** Симулирано плащане с банкова карта през {@link PaymentGateway} (реализиран чрез Adapter). */
public class CardPaymentProcessor implements PaymentProcessor {

    private final PaymentGateway gateway;

    public CardPaymentProcessor(PaymentGateway gateway) { this.gateway = gateway; }

    @Override
    public PaymentMethod method() { return PaymentMethod.CARD; }

    @Override
    public PaymentResult process(PaymentRequest r) {
        String number = r.cardNumber() == null ? "" : r.cardNumber().replaceAll("\\s+", "");
        if (!number.matches("\\d{16}")) {
            return failed("Номерът на картата трябва да съдържа 16 цифри.");
        }
        if (r.expiry() == null || !r.expiry().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return failed("Валидността трябва да е във формат ММ/ГГ.");
        }
        if (r.cvv() == null || !r.cvv().matches("\\d{3,4}")) {
            return failed("CVV кодът трябва да е 3 или 4 цифри.");
        }
        GatewayResponse resp = gateway.charge(new CardDetails(number, r.expiry(), r.cvv()), r.amount());
        String last4 = number.substring(12);
        if (resp.approved()) {
            return new PaymentResult(true, PaymentStatus.PAID, resp.transactionId(), last4, resp.message());
        }
        return new PaymentResult(false, PaymentStatus.FAILED, null, last4, resp.message());
    }

    private PaymentResult failed(String msg) {
        return new PaymentResult(false, PaymentStatus.FAILED, null, null, msg);
    }
}
