package com.fashionshop.designpatterns.factory;

import java.math.BigDecimal;

/** Входни данни за обработка на плащане. За наложен платеж данните за карта са null. */
public record PaymentRequest(BigDecimal amount, String orderRef, String cardNumber, String expiry, String cvv) {}
