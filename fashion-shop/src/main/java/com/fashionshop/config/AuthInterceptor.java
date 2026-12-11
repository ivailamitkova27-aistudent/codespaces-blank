package com.fashionshop.config;

import com.fashionshop.model.Customer;
import com.fashionshop.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Прост контрол на достъпа със сесия:
 * - /admin/** изисква роля ADMIN;
 * - количка, поръчки, профил и известия изискват влязъл потребител.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final CustomerService customers;

    public AuthInterceptor(CustomerService customers) { this.customers = customers; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute(SessionKeys.USER_ID);
        Customer user = userId == null ? null : customers.findById(userId).orElse(null);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin") && !user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Нямате достъп до тази страница.");
            return false;
        }
        return true;
    }
}
