package com.fashionshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Отстъпка (промо код). Типът определя кой алгоритъм (Strategy) ще се използва:
 * PERCENT - discountValue е процент; FIXED - discountValue е сума в лева;
 * THRESHOLD - discountValue е процент, прилаган само при поръчка >= minOrderAmount.
 */
@Entity
@Table(name = "discounts")
public class Discount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private DiscountType type;

    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(precision = 10, scale = 2)
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDate validUntil;

    public Discount() {}
    public Discount(String code, String description, DiscountType type, BigDecimal discountValue, BigDecimal minOrderAmount) {
        this.code = code; this.description = description; this.type = type;
        this.discountValue = discountValue; this.minOrderAmount = minOrderAmount;
    }

    public boolean isUsableToday() {
        return active && (validUntil == null || !validUntil.isBefore(LocalDate.now()));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public DiscountType getType() { return type; }
    public void setType(DiscountType type) { this.type = type; }
    public BigDecimal getDiscountValue() { return discountValue; }
    public void setDiscountValue(BigDecimal discountValue) { this.discountValue = discountValue; }
    public BigDecimal getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(BigDecimal minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
}
