package com.fashionshop.model;

public enum PaymentMethod {
    CARD("Банкова карта (симулирано)"),
    CASH_ON_DELIVERY("Наложен платеж");

    private final String label;
    PaymentMethod(String label) { this.label = label; }
    public String getLabel() { return label; }
}
