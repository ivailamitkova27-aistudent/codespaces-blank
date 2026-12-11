package com.fashionshop.controller;

import com.fashionshop.config.SessionKeys;
import com.fashionshop.dto.RegisterForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Customer;
import com.fashionshop.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final CustomerService customers;

    public AuthController(CustomerService customers) { this.customers = customers; }

    @GetMapping("/")
    public String home() { return "redirect:/products"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           HttpSession session, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) return "register";
        try {
            Customer c = customers.register(form);
            session.setAttribute(SessionKeys.USER_ID, c.getId());
            ra.addFlashAttribute("msg", "Добре дошли, " + c.getFirstName() + "! Регистрацията е успешна.");
            return "redirect:/products";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginForm() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model, RedirectAttributes ra) {
        Optional<Customer> user = customers.authenticate(email, password);
        if (user.isEmpty()) {
            model.addAttribute("error", "Грешен имейл или парола.");
            return "login";
        }
        session.setAttribute(SessionKeys.USER_ID, user.get().getId());
        ra.addFlashAttribute("msg", "Здравейте, " + user.get().getFirstName() + "!");
        return user.get().isAdmin() ? "redirect:/admin/products" : "redirect:/products";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/products";
    }
}
