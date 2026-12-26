package com.genpact.online_shopping_app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.genpact.online_shopping_app.entity.Role;
import com.genpact.online_shopping_app.entity.User;
import com.genpact.online_shopping_app.entity.Vendor;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.service.UserService;
import com.genpact.online_shopping_app.service.VendorService;

@Controller
public class RegistrationController {
    @Autowired
    private UserService userService;
    @Autowired
    private VendorService vendorService;

    @PostMapping("/signup")
    public ModelAndView registerUser(@RequestParam String name, @RequestParam String email,
            @RequestParam String phone, @RequestParam String password, @RequestParam String role) {
        ModelAndView mv = new ModelAndView();
        try {
            mv.setViewName("registration_view");

            if ("User".equals(role)) {   //if chosen role equals to User
                Role r = new Role();
                r.setRoleId(101);
                r.setRoleName("user");
                User user = new User(name, email, password, phone, r);
                mv.addObject("User", userService.registerUser(user));   //calls service method to save
            } else {
                Role r = new Role();
                r.setRoleId(102);
                r.setRoleName("vendor");
                Vendor vendor = new Vendor(name, email, password, phone, r);
                mv.addObject("Vendor", vendorService.register(vendor)); //calls service method to save
            }
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred during registration: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }
}