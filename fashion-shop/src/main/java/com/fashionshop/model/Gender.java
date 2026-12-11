package com.fashionshop.model;

public enum Gender {
    MEN("Мъже"), WOMEN("Жени"), UNISEX("Унисекс"), KIDS("Деца");

    private final String label;
    Gender(String label) { this.label = label; }
    public String getLabel() { return label; }
}
