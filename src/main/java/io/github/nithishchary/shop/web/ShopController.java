package io.github.nithishchary.shop.web;

import java.math.BigDecimal;
import java.security.Principal;

import io.github.nithishchary.shop.account.Account;
import io.github.nithishchary.shop.catalog.*;
import io.github.nithishchary.shop.checkout.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShopController {
    private final CatalogService catalog;
    private final OrderService service;
    private final OrderRepository orders;

    public ShopController(CatalogService catalog, OrderService service, OrderRepository orders) {
        this.catalog = catalog;
        this.service = service;
        this.orders = orders;
    }

    @GetMapping("/")
    String shop(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String category,
                @RequestParam(defaultValue = "") String sort, Model model) {
        model.addAttribute("results", catalog.search(q, category, sort));
        model.addAttribute("categories", Product.CATEGORIES);
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        return "shop";
    }

    @PostMapping("/cart/add")
    String add(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity,
               Principal user, RedirectAttributes flash) {
        service.add(user.getName(), productId, quantity);
        flash.addFlashAttribute("added", true);
        return "redirect:/";
    }

    @GetMapping("/cart")
    String cart(@RequestAttribute Account viewer, Model model) {
        model.addAttribute("cart", service.cart(viewer.getId()));
        return "cart";
    }

    @PostMapping("/cart/update")
    String update(@RequestParam Long productId, @RequestParam int quantity, Principal user) {
        service.update(user.getName(), productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    String remove(@RequestParam Long productId, Principal user) {
        service.remove(user.getName(), productId);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    String buy(@RequestParam BigDecimal displayedTotal, Principal user, RedirectAttributes flash) {
        OrderEntity order = service.checkout(user.getName(), displayedTotal);
        flash.addFlashAttribute("notice", "Order #" + order.getId() + " placed. No payment was taken.");
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    String history(@RequestAttribute Account viewer, Model model) {
        model.addAttribute("orders", orders.findByBuyerIdOrderByIdDesc(viewer.getId()));
        return "orders";
    }
}
