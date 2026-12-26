package com.genpact.online_shopping_app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import com.genpact.online_shopping_app.entity.Cart;
import com.genpact.online_shopping_app.entity.OrderEntity;
import com.genpact.online_shopping_app.entity.Product;
import com.genpact.online_shopping_app.entity.User;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.service.CartService;
import com.genpact.online_shopping_app.service.OrderService;
import com.genpact.online_shopping_app.service.ProductService;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private CartService cartService;
    @Autowired
    private ProductService productService;
    private List<OrderEntity> orderList = new LinkedList<>();
    
    @GetMapping("/view/all/order/{cartId}")
    public ModelAndView placedOrder(@PathVariable Integer cartId,HttpSession session) {
        ModelAndView mv = new ModelAndView();
        try {  
        	User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
                Integer virtualId = activeUser.getUserId();
                
            Cart cart = cartService.getCartById(cartId);
            if (cart == null) {
                throw new OnlineShoppingException("Cart not found for id: " + cartId);
            }
           
            Integer quantity = cart.getQuantity();
            List<Product> productList = productService.viewAllProducts();
            for(Product product:productList) {
            	if(product.getProductId().equals(cart.getvProductId())) {
            
            Float totalAmount = (float) (product.getPrice() * quantity);
            LocalDateTime orderDate = LocalDateTime.now();

            OrderEntity o = new OrderEntity();
            o.setCart(cart);
            o.setOrderDate(orderDate);
            o.setTotalAmount(totalAmount);
            o.setVirtualId(virtualId);
            orderList.add(o);
            
            mv.addObject("viewOrder", orderService.placeOrder(o));
            mv.setViewName("order_details");
            }
            }
            }
        } catch (OnlineShoppingException | DataIntegrityViolationException e) {          
            mv.addObject("error", "Already placed  the Order: " +"  " +e.getMessage());
            mv.setViewName("errorPage_view");
            
        }
        return mv;
    }

}
