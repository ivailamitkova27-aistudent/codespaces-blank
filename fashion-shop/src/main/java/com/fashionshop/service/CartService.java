package com.fashionshop.service;

import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Cart;
import com.fashionshop.model.CartItem;
import com.fashionshop.model.Customer;
import com.fashionshop.model.Inventory;
import com.fashionshop.repository.CartRepository;
import com.fashionshop.repository.CustomerRepository;
import com.fashionshop.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Управление на количката: добавяне, промяна на количество, премахване. Проверява наличностите. */
@Service
@Transactional
public class CartService {

    private final CartRepository carts;
    private final CustomerRepository customers;
    private final InventoryRepository inventory;

    public CartService(CartRepository carts, CustomerRepository customers, InventoryRepository inventory) {
        this.carts = carts;
        this.customers = customers;
        this.inventory = inventory;
    }

    public Cart getOrCreate(Long customerId) {
        return carts.findByCustomerId(customerId).orElseGet(() -> {
            Customer c = customers.findById(customerId).orElseThrow(() -> new BusinessException("Потребителят не е намерен."));
            Cart cart = new Cart();
            cart.setCustomer(c);
            return carts.save(cart);
        });
    }

    @Transactional(readOnly = true)
    public int itemCount(Long customerId) {
        return carts.findByCustomerId(customerId).map(Cart::getItemCount).orElse(0);
    }

    public void add(Long customerId, Long inventoryId, int quantity) {
        if (quantity <= 0) throw new BusinessException("Количеството трябва да е поне 1.");
        Inventory inv = inventory.findById(inventoryId).orElseThrow(() -> new BusinessException("Вариантът не е намерен."));
        if (!inv.getProduct().isActive()) throw new BusinessException("Продуктът не е наличен в момента.");

        Cart cart = getOrCreate(customerId);
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getInventory().getId().equals(inventoryId)).findFirst().orElse(null);
        int newQty = (existing == null ? 0 : existing.getQuantity()) + quantity;
        inv.ensureAvailable(newQty);   // хвърля InsufficientStockException при недостатъчна наличност

        if (existing == null) cart.getItems().add(new CartItem(cart, inv, newQty));
        else existing.setQuantity(newQty);
        carts.save(cart);
    }

    public void updateQuantity(Long customerId, Long itemId, int quantity) {
        Cart cart = getOrCreate(customerId);
        CartItem item = find(cart, itemId);
        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.getInventory().ensureAvailable(quantity);
            item.setQuantity(quantity);
        }
        carts.save(cart);
    }

    public void remove(Long customerId, Long itemId) {
        Cart cart = getOrCreate(customerId);
        cart.getItems().remove(find(cart, itemId));
        carts.save(cart);
    }

    public void clear(Long customerId) {
        Cart cart = getOrCreate(customerId);
        cart.getItems().clear();
        carts.save(cart);
    }

    private CartItem find(Cart cart, Long itemId) {
        return cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new BusinessException("Артикулът не е в количката."));
    }
}
