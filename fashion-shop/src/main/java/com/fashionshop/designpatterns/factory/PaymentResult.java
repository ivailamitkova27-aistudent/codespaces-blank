package com.fashionshop.designpatterns.factory;

import com.fashionshop.model.PaymentStatus;

/** Резултат от обработката на плащане. */
public record PaymentResult(boolean success, PaymentStatus status, String transactionRef,
                            String cardLast4, String message) {}
