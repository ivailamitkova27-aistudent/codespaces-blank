package com.fashionshop.controller;

import com.fashionshop.config.SessionKeys;
import com.fashionshop.designpatterns.facade.CheckoutFacade;
import com.fashionshop.dto.CheckoutRequest;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Order;
import com.fashionshop.model.PaymentMethod;
import com.fashionshop.service.CartService;
import com.fashionshop.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutFacade facade;
    private final CartService carts;
    private final CustomerService customers;

    public CheckoutController(CheckoutFacade facade, CartService carts, CustomerService customers) {
        this.facade = facade;
        this.carts = carts;
        this.customers = customers;
    }

    private Long uid(HttpSession s) { return (Long) s.getAttribute(SessionKeys.USER_ID); }

    private void fill(Model model, Long userId, String code, boolean gift) {
        model.addAttribute("cart", carts.getOrCreate(userId));
        model.addAttribute("addresses", customers.addressesOf(userId));
        model.addAttribute("methods", PaymentMethod.values());
        model.addAttribute("preview", facade.preview(userId, code, gift));
    }

    @GetMapping
    public String form(@RequestParam(required = false) String discountCode,
                       @RequestParam(defaultValue = "false") boolean giftWrap,
                       HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = uid(session);
        if (carts.getOrCreate(userId).isEmpty()) {
            ra.addFlashAttribute("error", "Количката е празна.");
            return "redirect:/cart";
        }
        fill(model, userId, discountCode, giftWrap);
        model.addAttribute("discountCode", discountCode);
        model.addAttribute("giftWrap", giftWrap);
        return "checkout";
    }

    @PostMapping
    public String place(@RequestParam(required = false) Long addressId,
                        @RequestParam(required = false) PaymentMethod paymentMethod,
                        @RequestParam(required = false) String discountCode,
                        @RequestParam(defaultValue = "false") boolean giftWrap,
                        @RequestParam(required = false) String cardNumber,
                        @RequestParam(required = false) String expiry,
                        @RequestParam(required = false) String cvv,
                        HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = uid(session);
        try {
            Order order = facade.checkout(userId, new CheckoutRequest(addressId, paymentMethod,
                    discountCode, giftWrap, cardNumber, expiry, cvv));
            ra.addFlashAttribute("msg", "Поръчка №" + order.getId() + " е създадена успешно!");
            return "redirect:/orders/" + order.getId();
        } catch (BusinessException e) {
            fill(model, userId, discountCode, giftWrap);
            model.addAttribute("discountCode", discountCode);
            model.addAttribute("giftWrap", giftWrap);
            model.addAttribute("error", e.getMessage());
            return "checkout";
        }
    }
}
