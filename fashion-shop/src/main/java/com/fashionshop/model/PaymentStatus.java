package com.fashionshop.model;

public enum PaymentStatus {
    PENDING("Очаква плащане"), PAID("Платена"), FAILED("Неуспешно"), REFUNDED("Възстановена");

    private final String label;
    PaymentStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
