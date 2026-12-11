package com.fashionshop.dto;

import com.fashionshop.model.Gender;
import java.math.BigDecimal;

/** Критерии за търсене и филтриране на продукти (свързват се директно от заявката). */
public class ProductFilter {

    private String q;
    private Long categoryId;
    private Gender gender;
    private String size;
    private String color;
    private String material;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String sort = "name";

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
