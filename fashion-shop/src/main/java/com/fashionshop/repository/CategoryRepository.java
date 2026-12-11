package com.fashionshop.repository;

import com.fashionshop.model.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByParentIsNullOrderByNameAsc();
    List<Category> findAllByOrderByNameAsc();
}
