package com.fashionshop.model;

public enum OrderStatus {
    PENDING("Очаква потвърждение"),
    CONFIRMED("Потвърдена"),
    SHIPPED("Изпратена"),
    DELIVERED("Доставена"),
    CANCELLED("Анулирана");

    private final String label;
    OrderStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
