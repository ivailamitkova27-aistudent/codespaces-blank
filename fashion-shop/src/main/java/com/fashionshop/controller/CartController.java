package com.fashionshop.controller;

import com.fashionshop.config.SessionKeys;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService carts;

    public CartController(CartService carts) { this.carts = carts; }

    private Long uid(HttpSession s) { return (Long) s.getAttribute(SessionKeys.USER_ID); }

    @GetMapping
    public String view(HttpSession session, Model model) {
        model.addAttribute("cart", carts.getOrCreate(uid(session)));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId, @RequestParam(required = false) Long inventoryId,
                      @RequestParam(defaultValue = "1") int quantity, HttpSession session, RedirectAttributes ra) {
        if (inventoryId == null) {
            ra.addFlashAttribute("error", "Моля, изберете размер и цвят.");
            return "redirect:/products/" + productId;
        }
        try {
            carts.add(uid(session), inventoryId, quantity);
            ra.addFlashAttribute("msg", "Артикулът е добавен в количката.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/products/" + productId;
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long itemId, @RequestParam int quantity, HttpSession session, RedirectAttributes ra) {
        try {
            carts.updateQuantity(uid(session), itemId, quantity);
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long itemId, HttpSession session, RedirectAttributes ra) {
        try {
            carts.remove(uid(session), itemId);
            ra.addFlashAttribute("msg", "Артикулът е премахнат.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }
}
