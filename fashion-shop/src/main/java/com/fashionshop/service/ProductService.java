package com.fashionshop.service;

import com.fashionshop.dto.ProductFilter;
import com.fashionshop.dto.ProductForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Category;
import com.fashionshop.model.Product;
import com.fashionshop.model.ProductImage;
import com.fashionshop.repository.CategoryRepository;
import com.fashionshop.repository.OrderItemRepository;
import com.fashionshop.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Управление и търсене на продукти. */
@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final CategoryService categoryService;
    private final OrderItemRepository orderItems;

    public ProductService(ProductRepository products, CategoryRepository categories,
                          CategoryService categoryService, OrderItemRepository orderItems) {
        this.products = products;
        this.categories = categories;
        this.categoryService = categoryService;
        this.orderItems = orderItems;
    }

    @Transactional(readOnly = true)
    public List<Product> search(ProductFilter filter, boolean onlyActive) {
        List<Long> categoryIds = filter.getCategoryId() == null ? null
                : categoryService.idsWithDescendants(filter.getCategoryId());
        return products.findAll(ProductSpecifications.filter(filter, categoryIds, onlyActive), sortFor(filter.getSort()));
    }

    private Sort sortFor(String sort) {
        if (sort == null) return Sort.by("name");
        return switch (sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "newest" -> Sort.by("id").descending();
            default -> Sort.by("name");
        };
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return products.findById(id).orElseThrow(() -> new BusinessException("Продуктът не е намерен."));
    }

    @Transactional(readOnly = true)
    public List<String> materials() { return products.findDistinctMaterials(); }

    public Product save(ProductForm f) {
        Product p;
        if (f.getId() == null) {
            if (products.existsBySkuIgnoreCase(f.getSku().trim())) {
                throw new BusinessException("Вече съществува продукт с този артикулен номер.");
            }
            p = new Product();
        } else {
            p = get(f.getId());
            boolean skuChanged = !p.getSku().equalsIgnoreCase(f.getSku().trim());
            if (skuChanged && products.existsBySkuIgnoreCase(f.getSku().trim())) {
                throw new BusinessException("Вече съществува продукт с този артикулен номер.");
            }
        }
        Category category = categories.findById(f.getCategoryId())
                .orElseThrow(() -> new BusinessException("Категорията не е намерена."));
        p.setSku(f.getSku().trim());
        p.setName(f.getName().trim());
        p.setDescription(f.getDescription());
        p.setPrice(f.getPrice());
        p.setBrand(f.getBrand());
        p.setMaterial(f.getMaterial());
        p.setSeason(f.getSeason());
        p.setGender(f.getGender());
        p.setCategory(category);
        p.setActive(f.isActive());

        if (f.getImageUrl() != null && !f.getImageUrl().isBlank()) {
            if (p.getImages().isEmpty()) {
                p.getImages().add(new ProductImage(p, f.getImageUrl().trim(), true));
            } else {
                p.getImages().get(0).setUrl(f.getImageUrl().trim());
            }
        }
        return products.save(p);
    }

    public void toggleActive(Long id) {
        Product p = get(id);
        p.setActive(!p.isActive());
    }

    /** Изтрива продукт само ако не фигурира в поръчки; иначе се препоръчва деактивиране. */
    public void delete(Long id) {
        Product p = get(id);
        if (orderItems.existsByProductId(id)) {
            throw new BusinessException("Продуктът фигурира в поръчки и не може да бъде изтрит. Деактивирайте го.");
        }
        products.delete(p);
    }
}
