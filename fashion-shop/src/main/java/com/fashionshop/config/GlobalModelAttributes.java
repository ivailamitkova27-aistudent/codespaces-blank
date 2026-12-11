package com.fashionshop.config;

import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Customer;
import com.fashionshop.service.CartService;
import com.fashionshop.service.CustomerService;
import com.fashionshop.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Добавя данни за хедъра (потребител, брой в количката, непрочетени известия) към всички изгледи. */
@ControllerAdvice
public class GlobalModelAttributes {

    private final CustomerService customers;
    private final CartService carts;
    private final NotificationService notifications;

    public GlobalModelAttributes(CustomerService customers, CartService carts, NotificationService notifications) {
        this.customers = customers;
        this.carts = carts;
        this.notifications = notifications;
    }

    @ModelAttribute
    public void addCommon(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute(SessionKeys.USER_ID);
        if (userId == null) return;
        Customer user = customers.findById(userId).orElse(null);
        if (user == null) return;
        model.addAttribute("currentUser", user);
        model.addAttribute("cartCount", carts.itemCount(userId));
        model.addAttribute("unreadCount", notifications.unreadCount(userId));
    }
}
