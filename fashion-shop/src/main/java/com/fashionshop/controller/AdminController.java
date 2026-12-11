package com.fashionshop.controller;

import com.fashionshop.dto.DiscountForm;
import com.fashionshop.dto.ProductFilter;
import com.fashionshop.dto.ProductForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.*;
import com.fashionshop.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Административен панел: продукти, наличности, категории, поръчки и отстъпки. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService products;
    private final CategoryService categories;
    private final InventoryService inventory;
    private final OrderService orders;
    private final DiscountService discounts;

    public AdminController(ProductService products, CategoryService categories, InventoryService inventory,
                           OrderService orders, DiscountService discounts) {
        this.products = products;
        this.categories = categories;
        this.inventory = inventory;
        this.orders = orders;
        this.discounts = discounts;
    }

    // ---------------- Продукти ----------------

    @GetMapping("/products")
    public String productList(@RequestParam(required = false) String q, Model model) {
        ProductFilter f = new ProductFilter();
        f.setQ(q);
        model.addAttribute("products", products.search(f, false));
        model.addAttribute("q", q);
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        addFormLists(model);
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        Product p = products.get(id);
        ProductForm f = new ProductForm();
        f.setId(p.getId());
        f.setSku(p.getSku());
        f.setName(p.getName());
        f.setDescription(p.getDescription());
        f.setPrice(p.getPrice());
        f.setBrand(p.getBrand());
        f.setMaterial(p.getMaterial());
        f.setSeason(p.getSeason());
        f.setGender(p.getGender());
        f.setCategoryId(p.getCategory().getId());
        f.setActive(p.isActive());
        f.setImageUrl(p.getImages().isEmpty() ? null : p.getImages().get(0).getUrl());
        model.addAttribute("form", f);
        addFormLists(model);
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                              Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            addFormLists(model);
            return "admin/product-form";
        }
        try {
            Product saved = products.save(form);
            ra.addFlashAttribute("msg", "Продуктът \"" + saved.getName() + "\" е запазен.");
            return "redirect:/admin/products/" + saved.getId() + "/inventory";
        } catch (BusinessException e) {
            addFormLists(model);
            model.addAttribute("error", e.getMessage());
            return "admin/product-form";
        }
    }

    @PostMapping("/products/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        products.toggleActive(id);
        ra.addFlashAttribute("msg", "Статусът на продукта е променен.");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            products.delete(id);
            ra.addFlashAttribute("msg", "Продуктът е изтрит.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    private void addFormLists(Model model) {
        model.addAttribute("categories", categories.all());
        model.addAttribute("genders", Gender.values());
    }

    // ---------------- Наличности ----------------

    @GetMapping("/products/{id}/inventory")
    public String inventoryPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", products.get(id));
        model.addAttribute("variants", inventory.forProduct(id));
        return "admin/inventory";
    }

    @PostMapping("/products/{id}/inventory")
    public String setStock(@PathVariable Long id, @RequestParam String sizeLabel, @RequestParam String colorName,
                           @RequestParam int quantity, RedirectAttributes ra) {
        try {
            inventory.setStock(id, sizeLabel, colorName, quantity);
            ra.addFlashAttribute("msg", "Наличността е обновена.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products/" + id + "/inventory";
    }

    @PostMapping("/products/{id}/inventory/{invId}/delete")
    public String deleteVariant(@PathVariable Long id, @PathVariable Long invId, RedirectAttributes ra) {
        try {
            inventory.delete(invId);
            ra.addFlashAttribute("msg", "Вариантът е изтрит.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products/" + id + "/inventory";
    }

    // ---------------- Категории ----------------

    @GetMapping("/categories")
    public String categoryPage(Model model) {
        model.addAttribute("categories", categories.all());
        model.addAttribute("roots", categories.rootCategories());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam String name, @RequestParam(required = false) Long parentId, RedirectAttributes ra) {
        try {
            categories.create(name, parentId);
            ra.addFlashAttribute("msg", "Категорията е добавена.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // ---------------- Поръчки ----------------

    @GetMapping("/orders")
    public String orderList(Model model) {
        model.addAttribute("orders", orders.all());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus status, RedirectAttributes ra) {
        try {
            orders.changeStatus(id, status);
            ra.addFlashAttribute("msg", "Статусът на поръчка №" + id + " е променен на \"" + status.getLabel() + "\".");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // ---------------- Отстъпки ----------------

    @GetMapping("/discounts")
    public String discountList(Model model) {
        model.addAttribute("discounts", discounts.all());
        model.addAttribute("form", new DiscountForm());
        model.addAttribute("types", DiscountType.values());
        return "admin/discounts";
    }

    @PostMapping("/discounts")
    public String createDiscount(@Valid @ModelAttribute("form") DiscountForm form, BindingResult result,
                                 Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("discounts", discounts.all());
            model.addAttribute("types", DiscountType.values());
            return "admin/discounts";
        }
        try {
            discounts.create(form);
            ra.addFlashAttribute("msg", "Отстъпката е създадена.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/discounts";
    }

    @PostMapping("/discounts/{id}/toggle")
    public String toggleDiscount(@PathVariable Long id, RedirectAttributes ra) {
        try {
            discounts.toggle(id);
            ra.addFlashAttribute("msg", "Статусът на отстъпката е променен.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/discounts";
    }
}
