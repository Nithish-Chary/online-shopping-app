package io.github.nithishchary.shop.web;

import java.math.BigDecimal;
import io.github.nithishchary.shop.account.*;
import io.github.nithishchary.shop.catalog.*;
import io.github.nithishchary.shop.checkout.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StaffController {
    private final AccountService access;
    private final CatalogService catalog;
    private final ProductRepository products;
    private final AccountRepository accounts;
    private final OrderRepository orders;

    public StaffController(AccountService access, CatalogService catalog, ProductRepository products,
                           AccountRepository accounts, OrderRepository orders) {
        this.access = access;
        this.catalog = catalog;
        this.products = products;
        this.accounts = accounts;
        this.orders = orders;
    }

    @GetMapping("/vendor")
    String inventory(@RequestAttribute Account viewer, Model model) {
        model.addAttribute("listings", products.findByVendorIdOrderByIdDesc(viewer.getId()));
        model.addAttribute("categories", Product.CATEGORIES);
        return "vendor";
    }

    @PostMapping("/vendor/save")
    String save(@RequestAttribute Account viewer, @RequestParam(required = false) Long id,
                @RequestParam String category, @RequestParam String name, @RequestParam String description,
                @RequestParam BigDecimal price, @RequestParam int stock, @RequestParam(required = false) Long revision,
                RedirectAttributes flash) {
        catalog.save(viewer.getId(), id, category, name, description, price, stock, revision);
        flash.addFlashAttribute("notice", "Product saved.");
        return "redirect:/vendor";
    }

    @PostMapping("/vendor/listing")
    String listing(@RequestAttribute Account viewer, @RequestParam Long id, @RequestParam boolean active,
                   @RequestParam Long revision, RedirectAttributes flash) {
        catalog.setListing(viewer.getId(), id, active, revision);
        flash.addFlashAttribute("notice", active ? "Product listed." : "Product archived.");
        return "redirect:/vendor";
    }

    @GetMapping("/admin")
    String dashboard(Model model) {
        model.addAttribute("accounts", accounts.findAll(Sort.by("id")));
        model.addAttribute("orders", orders.findAllByOrderByIdDesc());
        model.addAttribute("products", products.findAll(Sort.by("id")));
        return "admin";
    }

    @PostMapping("/admin/access")
    String changeAccess(@RequestParam Long id, @RequestParam boolean enabled, RedirectAttributes flash) {
        access.setAccess(id, enabled);
        flash.addFlashAttribute("notice", "Account access updated.");
        return "redirect:/admin";
    }
}
