package com.fashionshop.dto;

import com.fashionshop.model.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class DiscountForm {

    @NotBlank(message = "Въведете код.")
    @Size(max = 40)
    private String code;

    @Size(max = 200)
    private String description;

    @NotNull(message = "Изберете тип.")
    private DiscountType type = DiscountType.PERCENT;

    @NotNull(message = "Въведете стойност.")
    @DecimalMin(value = "0.01", message = "Стойността трябва да е положителна.")
    private BigDecimal discountValue;

    private BigDecimal minOrderAmount = BigDecimal.ZERO;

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
}
