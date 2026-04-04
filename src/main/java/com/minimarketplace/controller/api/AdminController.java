package com.minimarketplace.controller.api;

import com.minimarketplace.dto.request.AdminUserRoleUpdateRequest;
import com.minimarketplace.dto.request.AdminUserStatusUpdateRequest;
import com.minimarketplace.dto.response.ApiResponse;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.dto.response.UserResponse;
import com.minimarketplace.service.AdminService;
import com.minimarketplace.service.OrderService;
import com.minimarketplace.service.ProductService;
import com.minimarketplace.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for admin operations.
 * All endpoints require ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;

    /**
     * GET /api/v1/admin/users - Get all users
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        log.info("Admin: Get all users");

        List<UserResponse> users = userService.getAllUsers();

        ApiResponse<List<UserResponse>> response = ApiResponse.success(
                users,
                "Users retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/v1/admin/users/{id}/status - Update user status
     */
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable("id") Long userId,
            @Valid @RequestBody AdminUserStatusUpdateRequest request) {
        log.info("Admin: Update user status for user ID: {}", userId);

        UserResponse user = adminService.updateUserStatus(userId, request);

        ApiResponse<UserResponse> response = ApiResponse.success(
                user,
                "User status updated successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/v1/admin/users/{id}/roles - Update user role
     */
    @PatchMapping("/users/{id}/roles")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable("id") Long userId,
            @Valid @RequestBody AdminUserRoleUpdateRequest request) {
        log.info("Admin: Update user role for user ID: {}", userId);

        UserResponse user = adminService.updateUserRole(userId, request);

        ApiResponse<UserResponse> response = ApiResponse.success(
                user,
                "User role updated successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/v1/admin/users/{id} - Delete user
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteUser(
            @PathVariable("id") Long userId) {
        log.info("Admin: Delete user ID: {}", userId);

        adminService.deleteUser(userId);

        ApiResponse<Object> response = ApiResponse.success(
                null,
                "User deleted successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/admin/products - Get all products
     */
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        log.info("Admin: Get all products");

        List<ProductResponse> products = productService.getAllActiveProducts();

        ApiResponse<List<ProductResponse>> response = ApiResponse.success(
                products,
                "Products retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/v1/admin/products/{id} - Delete/deactivate product
     */
    @DeleteMapping("/products/{id}")
    public ResponseEntity<ApiResponse<Object>> deactivateProduct(
            @PathVariable("id") Long productId) {
        log.info("Admin: Deactivate product ID: {}", productId);

        productService.deactivateProduct(productId);

        ApiResponse<Object> response = ApiResponse.success(
                null,
                "Product deactivated successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/admin/orders - Get all orders
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        log.info("Admin: Get all orders");

        List<OrderResponse> orders = orderService.getAllOrders();

        ApiResponse<List<OrderResponse>> response = ApiResponse.success(
                orders,
                "Orders retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }
}
