package com.genpact.online_shopping_app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.genpact.online_shopping_app.entity.Admin;
import com.genpact.online_shopping_app.entity.Role;
import com.genpact.online_shopping_app.entity.User;
import com.genpact.online_shopping_app.entity.Vendor;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.service.AdminService;
import com.genpact.online_shopping_app.service.UserService;
import com.genpact.online_shopping_app.service.VendorService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private UserService userService;
    @Autowired
    private VendorService vendorService;

    @PostMapping("/login")
    public ModelAndView loginByRole(@RequestParam String email, @RequestParam String password, @RequestParam Integer role, HttpSession session) {
        ModelAndView mv = new ModelAndView();
        
        try {
            Role r = new Role();
            List<User> usersList = userService.getAllUsers();
            List<Vendor> vendorsList = vendorService.getAllVendors();
            Admin admin = new Admin();

            boolean validCredentials = false;

            if (role == 101) {
                for (User user : usersList) {
                    if (email.equals(user.getEmail()) && password.equals(user.getPassword())) {
                        session.setAttribute("activeUser", user);
                        mv.setViewName("user_index");
                        validCredentials = true;
                        break;
                    }
                }
            }  else if (role == 102) {
                for (Vendor vendor : vendorsList) {
                    if (email.equals(vendor.getEmail()) && password.equals(vendor.getPassword())) {
                        session.setAttribute("activeVendor", vendor);
                        mv.setViewName("vendor_index");
                        validCredentials = true;
                        break;
                    }
                }
            } else {
                admin.setEmail(System.getenv("SHOP_ADMIN_EMAIL"));
                admin.setPassword(System.getenv("SHOP_ADMIN_PASSWORD"));
                if (email.equals(admin.getEmail()) && password.equals(admin.getPassword())) {
                    mv.setViewName("admin_index");
                    validCredentials = true;
                }
            }

            if (!validCredentials) {
                mv.addObject("error", "Invalid email, password, or role");
                mv.setViewName("errorPage_view");
            }
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred during login: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }
}
