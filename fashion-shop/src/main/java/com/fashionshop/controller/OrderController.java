package com.fashionshop.controller;

import com.fashionshop.config.SessionKeys;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) { this.orders = orders; }

    private Long uid(HttpSession s) { return (Long) s.getAttribute(SessionKeys.USER_ID); }

    @GetMapping
    public String history(HttpSession session, Model model) {
        model.addAttribute("orders", orders.history(uid(session)));
        return "orders";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("order", orders.getForCustomer(id, uid(session)));
        return "order-details";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            orders.cancel(id, uid(session));
            ra.addFlashAttribute("msg", "Поръчка №" + id + " беше анулирана.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
