package com.fashionshop.controller;

import com.fashionshop.dto.ProductFilter;
import com.fashionshop.model.Gender;
import com.fashionshop.service.CategoryService;
import com.fashionshop.service.InventoryService;
import com.fashionshop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Публичен каталог: търсене, филтриране по категория/пол/размер/цвят/материал/цена и детайли. */
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService products;
    private final CategoryService categories;
    private final InventoryService inventory;

    public ProductController(ProductService products, CategoryService categories, InventoryService inventory) {
        this.products = products;
        this.categories = categories;
        this.inventory = inventory;
    }

    @GetMapping
    public String catalog(@ModelAttribute("filter") ProductFilter filter, Model model) {
        model.addAttribute("products", products.search(filter, true));
        model.addAttribute("rootCategories", categories.rootCategories());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("sizes", inventory.sizes());
        model.addAttribute("colors", inventory.colors());
        model.addAttribute("materials", products.materials());
        return "products";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("product", products.get(id));
        model.addAttribute("variants", inventory.forProduct(id));
        return "product-details";
    }
}
