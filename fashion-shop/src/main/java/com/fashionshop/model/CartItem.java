package com.fashionshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Ред в количката: конкретен вариант на продукт (размер + цвят) и количество. */
@Entity
@Table(name = "cart_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "inventory_id"}))
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @Column(nullable = false)
    private int quantity;

    public CartItem() {}
    public CartItem(Cart cart, Inventory inventory, int quantity) {
        this.cart = cart; this.inventory = inventory; this.quantity = quantity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }
    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Product getProduct() { return inventory.getProduct(); }

    public BigDecimal getLineTotal() {
        return inventory.getProduct().getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
