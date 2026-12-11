package com.fashionshop.designpatterns.factory;

import com.fashionshop.model.PaymentMethod;
import com.fashionshop.model.PaymentStatus;

/** Наложен платеж: плащането остава в статус PENDING до доставката. */
public class CashOnDeliveryProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod method() { return PaymentMethod.CASH_ON_DELIVERY; }

    @Override
    public PaymentResult process(PaymentRequest r) {
        return new PaymentResult(true, PaymentStatus.PENDING, "COD-" + r.orderRef(), null,
                "Плащането ще бъде извършено при доставка.");
    }
}
