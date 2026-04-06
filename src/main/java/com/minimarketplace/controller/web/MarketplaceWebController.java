package com.minimarketplace.controller.web;

import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.entity.Category;
import com.minimarketplace.security.CustomUserDetails;
import com.minimarketplace.service.CategoryService;
import com.minimarketplace.service.OrderService;
import com.minimarketplace.service.ProductService;
import com.minimarketplace.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Web controller for product pages and role-specific dashboards.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping
public class MarketplaceWebController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("/products")
    public String productsPage(@RequestParam(required = false) String search, Model model) {
        List<ProductResponse> products = (search == null || search.trim().isEmpty())
                ? productService.getAllActiveProducts()
                : productService.searchProducts(search);

        model.addAttribute("products", products);
        model.addAttribute("search", search == null ? "" : search.trim());
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetailsPage(@PathVariable Long id, Model model) {
        ProductResponse product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        if (hasRole(userDetails, "ROLE_ADMIN")) {
            return "redirect:/admin/dashboard";
        }
        if (hasRole(userDetails, "ROLE_SELLER")) {
            return "redirect:/seller/dashboard";
        }
        return "redirect:/buyer/dashboard";
    }

    @GetMapping("/buyer/dashboard")
    public String buyerDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<OrderResponse> orders = orderService.getOrdersByBuyer(userDetails.getId());
        List<ProductResponse> products = productService.getAllActiveProducts();

        model.addAttribute("user", userDetails);
        model.addAttribute("orders", orders);
        model.addAttribute("products", products.stream().limit(6).toList());
        return "buyer-dashboard";
    }

    @GetMapping("/seller/dashboard")
    public String sellerDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<ProductResponse> products = productService.getProductsBySeller(userDetails.getId());
        List<OrderResponse> orders = orderService.getOrdersBySeller(userDetails.getId());
        List<Category> categories = categoryService.getAllCategories();

        model.addAttribute("user", userDetails);
        model.addAttribute("products", products);
        model.addAttribute("orders", orders);
        model.addAttribute("categories", categories);
        return "seller-dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<UserResponse> users = userService.getAllUsers();
        List<ProductResponse> products = productService.getAllActiveProducts();
        List<OrderResponse> orders = orderService.getAllOrders();

        model.addAttribute("user", userDetails);
        model.addAttribute("users", users);
        model.addAttribute("products", products);
        model.addAttribute("orders", orders);
        return "admin-dashboard";
    }

    private boolean hasRole(CustomUserDetails userDetails, String role) {
        return userDetails.getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
