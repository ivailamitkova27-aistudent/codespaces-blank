package com.fashionshop.service;

import com.fashionshop.dto.ProductFilter;
import com.fashionshop.model.Inventory;
import com.fashionshop.model.Product;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** Динамични критерии за търсене и филтриране на продуктите (JPA Criteria API). */
public final class ProductSpecifications {

    private ProductSpecifications() {}

    private static boolean has(String s) { return s != null && !s.isBlank(); }

    public static Specification<Product> filter(ProductFilter f, List<Long> categoryIds, boolean onlyActive) {
        return (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> p = new ArrayList<>();

            if (onlyActive) p.add(cb.isTrue(root.get("active")));

            if (has(f.getQ())) {
                String like = "%" + f.getQ().trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("brand")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (categoryIds != null && !categoryIds.isEmpty()) {
                p.add(root.get("category").get("id").in(categoryIds));
            }
            if (f.getGender() != null) p.add(cb.equal(root.get("gender"), f.getGender()));
            if (has(f.getMaterial())) p.add(cb.equal(root.get("material"), f.getMaterial()));
            if (f.getMinPrice() != null) p.add(cb.greaterThanOrEqualTo(root.get("price"), f.getMinPrice()));
            if (f.getMaxPrice() != null) p.add(cb.lessThanOrEqualTo(root.get("price"), f.getMaxPrice()));

            // Размер / цвят: само продукти, които имат такъв вариант В НАЛИЧНОСТ
            if (has(f.getSize()) || has(f.getColor())) {
                Join<Product, Inventory> inv = root.join("inventory", JoinType.INNER);
                p.add(cb.greaterThan(inv.get("quantity"), 0));
                if (has(f.getSize())) p.add(cb.equal(inv.get("sizeLabel"), f.getSize()));
                if (has(f.getColor())) p.add(cb.equal(inv.get("colorName"), f.getColor()));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
