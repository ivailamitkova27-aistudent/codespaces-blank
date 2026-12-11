package com.fashionshop.controller;

import com.fashionshop.config.SessionKeys;
import com.fashionshop.dto.AddressForm;
import com.fashionshop.dto.ProfileForm;
import com.fashionshop.exception.BusinessException;
import com.fashionshop.model.Customer;
import com.fashionshop.service.CustomerService;
import com.fashionshop.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Профил, адреси за доставка и известия на клиента. */
@Controller
public class ProfileController {

    private final CustomerService customers;
    private final NotificationService notifications;

    public ProfileController(CustomerService customers, NotificationService notifications) {
        this.customers = customers;
        this.notifications = notifications;
    }

    private Long uid(HttpSession s) { return (Long) s.getAttribute(SessionKeys.USER_ID); }

    private void fill(Model model, Long userId, ProfileForm profile, AddressForm address) {
        model.addAttribute("profileForm", profile);
        model.addAttribute("addressForm", address);
        model.addAttribute("addresses", customers.addressesOf(userId));
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Customer c = customers.findById(uid(session)).orElseThrow();
        ProfileForm pf = new ProfileForm();
        pf.setFirstName(c.getFirstName());
        pf.setLastName(c.getLastName());
        pf.setPhone(c.getPhone());
        fill(model, c.getId(), pf, new AddressForm());
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                              HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = uid(session);
        if (result.hasErrors()) {
            model.addAttribute("addressForm", new AddressForm());
            model.addAttribute("addresses", customers.addressesOf(userId));
            return "profile";
        }
        try {
            customers.updateProfile(userId, form);
            ra.addFlashAttribute("msg", "Профилът е обновен.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/addresses")
    public String addAddress(@Valid @ModelAttribute("addressForm") AddressForm form, BindingResult result,
                             HttpSession session, Model model, RedirectAttributes ra) {
        Long userId = uid(session);
        if (result.hasErrors()) {
            Customer c = customers.findById(userId).orElseThrow();
            ProfileForm pf = new ProfileForm();
            pf.setFirstName(c.getFirstName());
            pf.setLastName(c.getLastName());
            pf.setPhone(c.getPhone());
            model.addAttribute("profileForm", pf);
            model.addAttribute("addresses", customers.addressesOf(userId));
            return "profile";
        }
        customers.addAddress(userId, form);
        ra.addFlashAttribute("msg", "Адресът е добавен.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/addresses/{id}/default")
    public String makeDefault(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        customers.setDefault(uid(session), id);
        ra.addFlashAttribute("msg", "Основният адрес е променен.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/addresses/{id}/delete")
    public String deleteAddress(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            customers.deleteAddress(uid(session), id);
            ra.addFlashAttribute("msg", "Адресът е изтрит.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @GetMapping("/notifications")
    public String notificationsPage(HttpSession session, Model model) {
        model.addAttribute("notifications", notifications.forCustomer(uid(session)));
        return "notifications";
    }

    @PostMapping("/notifications/read-all")
    public String readAll(HttpSession session) {
        notifications.markAllRead(uid(session));
        return "redirect:/notifications";
    }
}
