package com.fashionshop.repository;

import com.fashionshop.model.Inventory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByProductIdOrderBySizeLabelAscColorNameAsc(Long productId);
    Optional<Inventory> findByProductIdAndSizeLabelAndColorName(Long productId, String sizeLabel, String colorName);

    @Query("select distinct i.sizeLabel from Inventory i order by i.sizeLabel")
    List<String> findDistinctSizes();

    @Query("select distinct i.colorName from Inventory i order by i.colorName")
    List<String> findDistinctColors();
}
