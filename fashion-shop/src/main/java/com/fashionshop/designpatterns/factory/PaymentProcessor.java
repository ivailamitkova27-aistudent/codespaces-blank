package com.fashionshop.designpatterns.factory;

import com.fashionshop.model.PaymentMethod;

/** Общ интерфейс за обработка на плащания (продуктът на фабриката). */
public interface PaymentProcessor {
    PaymentMethod method();
    PaymentResult process(PaymentRequest request);
}
