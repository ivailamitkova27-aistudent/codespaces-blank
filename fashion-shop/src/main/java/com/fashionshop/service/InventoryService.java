package com.fashionshop.service;

import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Inventory;
import com.fashionshop.model.Product;
import com.fashionshop.repository.InventoryRepository;
import com.fashionshop.repository.OrderItemRepository;
import com.fashionshop.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Управление на наличностите по размер и цвят. */
@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventory;
    private final ProductRepository products;
    private final OrderItemRepository orderItems;

    public InventoryService(InventoryRepository inventory, ProductRepository products, OrderItemRepository orderItems) {
        this.inventory = inventory;
        this.products = products;
        this.orderItems = orderItems;
    }

    @Transactional(readOnly = true)
    public List<Inventory> forProduct(Long productId) {
        return inventory.findByProductIdOrderBySizeLabelAscColorNameAsc(productId);
    }

    @Transactional(readOnly = true)
    public Inventory get(Long inventoryId) {
        return inventory.findById(inventoryId).orElseThrow(() -> new BusinessException("Вариантът не е намерен."));
    }

    @Transactional(readOnly = true)
    public List<String> sizes() { return inventory.findDistinctSizes(); }

    @Transactional(readOnly = true)
    public List<String> colors() { return inventory.findDistinctColors(); }

    /** Задава количество за вариант (създава го, ако не съществува). */
    public Inventory setStock(Long productId, String size, String color, int quantity) {
        if (size == null || size.isBlank() || color == null || color.isBlank()) {
            throw new BusinessException("Въведете размер и цвят.");
        }
        if (quantity < 0) throw new BusinessException("Количеството не може да е отрицателно.");
        Product product = products.findById(productId).orElseThrow(() -> new BusinessException("Продуктът не е намерен."));
        Inventory inv = inventory.findByProductIdAndSizeLabelAndColorName(productId, size.trim(), color.trim())
                .orElseGet(() -> {
                    Inventory created = new Inventory(product, size.trim(), color.trim(), 0);
                    product.getInventory().add(created);
                    return created;
                });
        inv.setQuantity(quantity);
        return inventory.save(inv);
    }

    public void delete(Long inventoryId) {
        Inventory inv = get(inventoryId);
        if (orderItems.existsByInventoryId(inventoryId)) {
            throw new BusinessException("Вариантът фигурира в поръчки. Задайте количество 0 вместо да го изтривате.");
        }
        inv.getProduct().getInventory().remove(inv);
        inventory.delete(inv);
    }
}
