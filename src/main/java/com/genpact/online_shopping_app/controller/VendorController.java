package com.genpact.online_shopping_app.controller;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.genpact.online_shopping_app.entity.Product;
import com.genpact.online_shopping_app.entity.User;
import com.genpact.online_shopping_app.entity.Vendor;
import com.genpact.online_shopping_app.exception.OnlineShoppingException;
import com.genpact.online_shopping_app.service.ProductService;
import com.genpact.online_shopping_app.service.VendorService;

import jakarta.servlet.http.HttpSession;

@Controller
public class VendorController {

    @Autowired
    ProductService productService;
    @Autowired
    VendorService vendorService;
    private List<Product> productList = new LinkedList<>();

    @PostMapping("/product")
    public ModelAndView addNewProduct(
            @RequestParam String category,
            @RequestParam String productName,
            @RequestParam String productDescription,
            @RequestParam Integer price,
            @RequestParam Integer stockQuantity, HttpSession session) {
        ModelAndView mv = new ModelAndView();
        try {
            Vendor activeVendor = (Vendor) session.getAttribute("activeVendor");
            if (activeVendor != null) {
                Product product = new Product(category, productName, productDescription, price, stockQuantity);
                productList.add(product);
                mv.setViewName("product_details_view");
                mv.addObject("product", productService.addNewProduct(product));
            }
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while adding new product: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

    @GetMapping("/view/all/products")
    public ModelAndView viewAllProducts() {
        ModelAndView mv = new ModelAndView();
        try {
            mv.setViewName("product_view");
            List<Product> productList = productService.viewAllProducts();
            mv.addObject("productList", productList);
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while fetching all products: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

    @GetMapping("view/all/remove/product/{productId}")
    public ModelAndView deleteProduct(@PathVariable Integer productId, HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        try {
            boolean found = false;
            Vendor activeVendor = (Vendor) session.getAttribute("activeVendor");
            if (activeVendor != null) {
                List<Product> productList = productService.viewAllProducts();
                for (Product product : productList) {
                    if (product.getProductId().equals(productId)) {
                        found = true;
                        productService.deleteProductById(productId);
                        modelAndView.addObject("deleted", "Product deleted successfully");
                        modelAndView.setViewName("delete_message_view");
                        break;
                    }
                    if (!found) {
                        modelAndView.addObject("error", "Failed to delete product: " + productId);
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

    @GetMapping("/products/category/{category}")
    public ModelAndView searchProductsByCategory(@PathVariable String category) {
        ModelAndView mv = new ModelAndView();
        try {
            mv.setViewName("product_view");
            List<Product> productList = productService.searchProductByCategory(category);
            mv.addObject("productList", productList);
        } catch (OnlineShoppingException e) {
            mv.addObject("error", "An error occurred while searching products by category: " + e.getMessage());
            mv.setViewName("errorPage_view");
        }
        return mv;
    }

    @GetMapping("view/all/update/product/{productId}")
    public ModelAndView editProduct(@PathVariable Integer productId, HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        try {
            boolean found = false;
            Vendor activeVendor = (Vendor) session.getAttribute("activeVendor");
            if (activeVendor != null) {
                List<Product> productList = productService.viewAllProducts();
                for (Product product : productList) {
                    if (product.getProductId().equals(productId)) {
                        found = true;
                        modelAndView.setViewName("update_product");
                        modelAndView.addObject("productId", productId);
                    }
                }
            }
            if (!found) {
                modelAndView.addObject("error", "Product not found with id: " + productId);
                modelAndView.setViewName("errorPage_view");
            }
        } catch (OnlineShoppingException e) {
            modelAndView.addObject("error", "An error occurred while editing product: " + e.getMessage());
            modelAndView.setViewName("errorPage_view");
        }
        return modelAndView;
    }

    @PostMapping("view/all/update/product/update/product")
    public ModelAndView updateProduct(@RequestParam Integer productId,
            @RequestParam String category,
            @RequestParam String productName,
            @RequestParam String productDescription,
            @RequestParam Integer price,
            @RequestParam Integer stockQuantity, HttpSession session) {
        ModelAndView modelAndView = new ModelAndView();
        try {
            Vendor activeVendor = (Vendor) session.getAttribute("activeVendor");
            if (activeVendor != null) {
                Optional<Product> optional = productService.viewByProductId(productId);
                if (optional.isPresent()) {
                    Product product = optional.get();
                    product.setProductId(productId);
                    product.setCategory(category);
                    product.setProductName(productName);
                    product.setProductDescription(productDescription);
                    product.setPrice(price);
                    product.setStockQuantity(stockQuantity);
                    productService.addNewProduct(product);
                    modelAndView.setViewName("errorPage_view");
                    modelAndView.addObject("update", "Product updated successfully ");
                }
            }
        } catch (OnlineShoppingException e) {
            modelAndView.addObject("error", "An error occurred while updating product: " + e.getMessage());
            modelAndView.setViewName("errorPage_view");
        }
        return modelAndView;
    }
}
