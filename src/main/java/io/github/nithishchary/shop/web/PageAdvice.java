package io.github.nithishchary.shop.web;

import java.security.Principal;
import io.github.nithishchary.shop.ShopException;
import io.github.nithishchary.shop.account.*;
import io.github.nithishchary.shop.checkout.*;
import jakarta.servlet.http.*;
import org.springframework.core.env.Environment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class PageAdvice {
    private final AccountRepository accounts;
    private final CartRepository carts;
    private final Environment env;

    public PageAdvice(AccountRepository accounts, CartRepository carts, Environment env) {
        this.accounts = accounts;
        this.carts = carts;
        this.env = env;
    }

    @ModelAttribute
    public void header(Model model, Principal principal, HttpServletRequest request) {
        model.addAttribute("demo", env.matchesProfiles("demo & !mysql"));
        if (principal == null) return;
        Account user = accounts.findByEmail(principal.getName()).orElse(null);
        if (user == null || !user.isEnabled()) {
            request.getSession().invalidate();
            throw new AccessDeniedException("Account unavailable");
        }
        request.setAttribute("viewer", user);
        model.addAttribute("viewer", user);
        if (user.getRole() == Role.CUSTOMER) {
            int units = carts.findByBuyerIdOrderByProductId(user.getId()).stream()
                    .mapToInt(CartItem::getQuantity).sum();
            model.addAttribute("units", units);
        }
    }

    @ExceptionHandler(ShopException.class)
    public String explain(ShopException failure, HttpServletRequest request, RedirectAttributes flash) {
        flash.addFlashAttribute("problem", failure.getMessage());
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/vendor")) return "redirect:/vendor";
        if (path.startsWith("/admin")) return "redirect:/admin";
        if (path.equals("/signup")) return "redirect:/signup";
        if (path.equals("/checkout") || path.startsWith("/cart/")) return "redirect:/cart";
        return "redirect:/";
    }
}
