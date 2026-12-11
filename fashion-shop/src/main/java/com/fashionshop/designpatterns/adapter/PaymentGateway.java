package com.fashionshop.designpatterns.adapter;

import java.math.BigDecimal;

/** Целевият интерфейс (Target), който очаква нашето приложение. */
public interface PaymentGateway {

    record CardDetails(String number, String expiry, String cvv) {}

    record GatewayResponse(boolean approved, String transactionId, String message) {}

    GatewayResponse charge(CardDetails card, BigDecimal amount);
}
