package com.fashionshop.model;

public enum ShipmentStatus {
    PREPARING("В подготовка"), SHIPPED("Изпратена"), DELIVERED("Доставена"), CANCELLED("Отказана");

    private final String label;
    ShipmentStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
