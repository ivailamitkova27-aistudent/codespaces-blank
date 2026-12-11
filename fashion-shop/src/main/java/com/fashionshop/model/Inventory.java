package com.fashionshop.model;

import com.fashionshop.exception.InsufficientStockException;
import jakarta.persistence.*;

/**
 * Наличност на конкретен вариант на продукт (размер + цвят).
 * Бизнес правилата за наличността са капсулирани в самия клас.
 */
@Entity
@Table(name = "inventory",
        uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "size_label", "color_name"}))
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "size_label", nullable = false, length = 20)
    private String sizeLabel;

    @Column(name = "color_name", nullable = false, length = 40)
    private String colorName;

    @Column(nullable = false)
    private int quantity;

    public Inventory() {}
    public Inventory(Product product, String sizeLabel, String colorName, int quantity) {
        this.product = product; this.sizeLabel = sizeLabel; this.colorName = colorName; this.quantity = quantity;
    }

    /** Проверява дали има поне {@code requested} бройки; иначе хвърля изключение. */
    public void ensureAvailable(int requested) {
        if (requested <= 0) {
            throw new IllegalArgumentException("Количеството трябва да е положително число.");
        }
        if (requested > quantity) {
            throw new InsufficientStockException("Недостатъчна наличност за \"" + product.getName() + "\" ("
                    + sizeLabel + ", " + colorName + "): налични " + quantity + ", заявени " + requested + ".");
        }
    }

    /** Намалява наличността (след успешна поръчка). */
    public void decrease(int amount) {
        ensureAvailable(amount);
        quantity -= amount;
    }

    /** Увеличава наличността (при анулиране на поръчка или зареждане). */
    public void increase(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Количеството трябва да е положително число.");
        quantity += amount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getSizeLabel() { return sizeLabel; }
    public void setSizeLabel(String sizeLabel) { this.sizeLabel = sizeLabel; }
    public String getColorName() { return colorName; }
    public void setColorName(String colorName) { this.colorName = colorName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getLabel() { return sizeLabel + " / " + colorName; }
}
