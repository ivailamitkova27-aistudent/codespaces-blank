package com.fashionshop.model;

public enum DiscountType {
    PERCENT("Процентна отстъпка"),
    FIXED("Фиксирана отстъпка"),
    THRESHOLD("Процент при достигане на минимална стойност");

    private final String label;
    DiscountType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
