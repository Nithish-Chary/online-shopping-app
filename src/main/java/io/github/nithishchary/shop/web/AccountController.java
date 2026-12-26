package io.github.nithishchary.shop.web;

import java.security.Principal;
import io.github.nithishchary.shop.account.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {
    private final AccountService accounts;
    private final ObjectProvider<DemoData> demo;

    public AccountController(AccountService accounts, ObjectProvider<DemoData> demo) {
        this.accounts = accounts;
        this.demo = demo;
    }

    @GetMapping("/signin")
    String login(Principal user) { return user == null ? "signin" : "redirect:/home"; }

    @GetMapping("/signup")
    String signup(Principal user) { return user == null ? "signup" : "redirect:/home"; }

    @PostMapping("/signup")
    String register(@RequestParam String name, @RequestParam String email, @RequestParam String password,
                    @RequestParam Role role, RedirectAttributes flash, Principal user) {
        if (user != null) return "redirect:/home";
        accounts.register(name, email, password, role);
        flash.addFlashAttribute("notice", "Account created. Sign in with the email and password you chose.");
        return "redirect:/signin";
    }

    @PostMapping("/try/{role}")
    String tryDemo(@PathVariable Role role, HttpServletRequest request, Principal user) throws ServletException {
        if (user != null) return "redirect:/home";
        DemoData sample = demo.getIfAvailable();
        if (sample == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        sample.signIn(role, request);
        return "redirect:/home";
    }

    @GetMapping("/home")
    String home(@RequestAttribute Account viewer) {
        return switch (viewer.getRole()) {
            case ADMIN -> "redirect:/admin";
            case VENDOR -> "redirect:/vendor";
            case CUSTOMER -> "redirect:/";
        };
    }
}
