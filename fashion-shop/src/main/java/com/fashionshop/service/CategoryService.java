package com.fashionshop.service;

import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Category;
import com.fashionshop.repository.CategoryRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) { this.categories = categories; }

    @Transactional(readOnly = true)
    public List<Category> rootCategories() { return categories.findByParentIsNullOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public List<Category> all() { return categories.findAllByOrderByNameAsc(); }

    /** Идентификатор на категорията заедно с всички нейни подкатегории (за филтриране). */
    @Transactional(readOnly = true)
    public List<Long> idsWithDescendants(Long categoryId) {
        List<Long> ids = new ArrayList<>();
        categories.findById(categoryId).ifPresent(c -> collect(c, ids));
        return ids;
    }

    private void collect(Category c, List<Long> ids) {
        ids.add(c.getId());
        for (Category child : c.getChildren()) collect(child, ids);
    }

    public Category create(String name, Long parentId) {
        if (name == null || name.isBlank()) throw new BusinessException("Въведете име на категория.");
        Category parent = parentId == null ? null : categories.findById(parentId).orElse(null);
        return categories.save(new Category(name.trim(), parent));
    }
}
