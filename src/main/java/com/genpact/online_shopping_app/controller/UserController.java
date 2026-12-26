package com.genpact.online_shopping_app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.genpact.online_shopping_app.entity.Cart;
import com.genpact.online_shopping_app.entity.OrderEntity;
import com.genpact.online_shopping_app.entity.Product;
import com.genpact.online_shopping_app.entity.User;
import com.genpact.online_shopping_app.entity.Vendor;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.service.CartService;
import com.genpact.online_shopping_app.service.OrderService;
import com.genpact.online_shopping_app.service.ProductService;
import com.genpact.online_shopping_app.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CartService cartService;
    @Autowired
    private UserService userService;
    @Autowired
    private OrderService orderService;

    @GetMapping("view/all")
    public ModelAndView viewAllProducts() {            // user can view all the produts.
        ModelAndView mv = new ModelAndView();
        try {
            mv.setViewName("all_products_user_view");
            List<Product> productList = productService.viewAllProducts();
            mv.addObject("productList", productList);
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while fetching products: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

    @GetMapping("view/add/cart/{productId}")
    public ModelAndView addToCart(@PathVariable("productId") Integer productId, @RequestParam Integer quantity,
            @RequestParam("userId") Integer userId, HttpSession session) {
        ModelAndView mv = new ModelAndView();
        try {
            User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
            
                Cart cart = new Cart(productId, userId, quantity);

                mv.addObject("userCart", cartService.addToCart(cart));
                mv.setViewName("addToCart_view");
            }
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while adding to cart: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

    @GetMapping("view/all/cart")
    public ModelAndView viewAllCartItems(HttpSession session) {
        ModelAndView mv = new ModelAndView();
        try {
            User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
                Integer virtualId = activeUser.getUserId();
                mv.setViewName("cart_view");
                List<Product> productList = productService.viewAllProducts();
                List<Cart> cartItems = cartService.viewAllByVirtualId(virtualId);
               
                mv.addObject("cartItems", cartItems);
                mv.addObject("productList", productList);
            }
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while fetching cart items: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }
    
    @GetMapping("view/all/delete/{cartId}")
    public ModelAndView deleteCart(@PathVariable Integer cartId, HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        try {
            boolean found = false;
            User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
            	 Integer virtualId = activeUser.getUserId();
            	List<Cart> cartItems = cartService.viewAllByVirtualId(virtualId);
                for (Cart cart:cartItems) {
                    if (cart.getCartId().equals(cartId)) {
                        found = true;
                        cartService.deleteCartById(cartId);
                        modelAndView.addObject("deleted", "Cart deleted successfully");
                        modelAndView.setViewName("delete_message_view");
                        break;
                    }
                    if (!found) {
                        modelAndView.addObject("error", "Failed to delete product");
                        modelAndView.setViewName("errorPage_deleted_view");
                    }
                }
            }
        } catch (OnlineShoppingException e) {
            modelAndView.addObject("error", "An error occurred while deleting product: " + e.getMessage());
            modelAndView.setViewName("errorPage_view");
        }
        return modelAndView;
    }
    @GetMapping("view/all/update/{cartId}")
    public ModelAndView updateCart(@PathVariable Integer cartId,@RequestParam Integer quantity, HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        try {
            boolean found = false;
            User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
            	 Integer virtualId = activeUser.getUserId();
            	List<Cart> cartItems = cartService.viewAllByVirtualId(virtualId);
                for (Cart cart:cartItems) {
                    if (cart.getCartId().equals(cartId)) {
                        found = true;
                        cart.setQuantity(quantity);
                        cartService.addToCart(cart);
                        modelAndView.addObject("updated", "Cart Updated successfully");
                        modelAndView.setViewName("delete_message_view");
                        break;
                    }
                    if (!found) {
                        modelAndView.addObject("error", "Failed to delete product");
                        modelAndView.setViewName("errorPage_deleted_view");
                    }
                }
            }
        } catch (OnlineShoppingException e) {
            modelAndView.addObject("error", "An error occurred while deleting product: " + e.getMessage());
            modelAndView.setViewName("errorPage_view");
        }
        return modelAndView;
    }

    @GetMapping("/ordersView")
    public ModelAndView viewAllOrders(HttpSession session) {
        ModelAndView mv = new ModelAndView();
        try {
            User activeUser = (User) session.getAttribute("activeUser");
            if (activeUser != null) {
                Integer virtualId = activeUser.getUserId();
                
                List<OrderEntity> orderList = orderService.viewByVirtualId(virtualId);
                List<Product> productList = productService.viewAllProducts();
                List<Cart> cartItems = cartService.viewAllByVirtualId(virtualId);
               
                mv.addObject("cartItems", cartItems);
                mv.addObject("productList", productList);
                mv.addObject("orderList",orderList );
            	mv.setViewName("order_details_user");              		
	                	
                	} 
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while fetching orders: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }
    
    @GetMapping("/productsearch/{productName}")
    public ModelAndView searchProductByName(@RequestParam String productName) {
        ModelAndView mv = new ModelAndView();
        try {
            List<Product> productList = productService.searchByProductName(productName);
            mv.addObject("productList", productList);
            mv.setViewName("user_search_product_view");
        }catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while fetching orders: ");
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

}
