package com.fashionshop.dto;

import com.fashionshop.model.PaymentMethod;

/** Данни от формата за завършване на поръчка. */
public record CheckoutRequest(Long addressId, PaymentMethod paymentMethod, String discountCode,
                              boolean giftWrap, String cardNumber, String expiry, String cvv) {}
