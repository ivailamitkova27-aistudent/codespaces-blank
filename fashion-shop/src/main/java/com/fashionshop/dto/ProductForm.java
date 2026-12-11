package com.fashionshop.dto;

import com.fashionshop.model.Gender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Форма за добавяне/редакция на продукт от администратор. */
public class ProductForm {

    private Long id;

    @NotBlank(message = "Въведете артикулен номер.")
    @Size(max = 40)
    private String sku;

    @NotBlank(message = "Въведете наименование.")
    @Size(max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Въведете цена.")
    @DecimalMin(value = "0.01", message = "Цената трябва да е по-голяма от 0.")
    private BigDecimal price;

    @Size(max = 80)
    private String brand;

    @Size(max = 80)
    private String material;

    @Size(max = 40)
    private String season;

    @NotNull(message = "Изберете за кого е продуктът.")
    private Gender gender = Gender.UNISEX;

    @NotNull(message = "Изберете категория.")
    private Long categoryId;

    @Size(max = 500)
    private String imageUrl;

    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
