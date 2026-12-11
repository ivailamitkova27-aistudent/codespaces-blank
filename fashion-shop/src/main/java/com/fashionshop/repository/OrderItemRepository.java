package com.fashionshop.repository;

import com.fashionshop.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByProductId(Long productId);
    boolean existsByInventoryId(Long inventoryId);
}
