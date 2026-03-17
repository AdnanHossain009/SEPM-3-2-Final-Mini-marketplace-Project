package com.minimarketplace.controller.api;

import com.minimarketplace.dto.request.OrderCreateRequest;
import com.minimarketplace.dto.response.ApiResponse;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.enums.OrderStatus;
import com.minimarketplace.security.CustomUserDetails;
import com.minimarketplace.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for order management endpoints.
 * Handles order creation and retrieval with proper authorization.
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/v1/orders - Place a new order (BUYER only)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody OrderCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Place order request received from buyer ID: {}", userDetails.getId());

        OrderResponse order = orderService.placeOrder(request, userDetails.getId());

        ApiResponse<OrderResponse> response = ApiResponse.created(
                order,
                "Order placed successfully"
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * GET /api/v1/orders/{id} - Get order by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable("id") Long orderId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Get order ID: {} by user ID: {}", orderId, userDetails.getId());

        OrderResponse order = orderService.getOrderById(orderId, userDetails.getId());

        ApiResponse<OrderResponse> response = ApiResponse.success(
                order,
                "Order retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/orders - Get orders for current user
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getUserOrders(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false, defaultValue = "buyer") String type) {
        log.info("Get orders for user ID: {} as type: {}", userDetails.getId(), type);

        List<OrderResponse> orders;
        if ("seller".equalsIgnoreCase(type)) {
            orders = orderService.getOrdersBySeller(userDetails.getId());
        } else {
            orders = orderService.getOrdersByBuyer(userDetails.getId());
        }

        ApiResponse<List<OrderResponse>> response = ApiResponse.success(
                orders,
                "Orders retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/v1/orders/{id}/status - Update order status (ADMIN only)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable("id") Long orderId,
            @RequestParam OrderStatus status) {
        log.info("Update order ID: {} to status: {}", orderId, status);

        OrderResponse order = orderService.updateOrderStatus(orderId, status);

        ApiResponse<OrderResponse> response = ApiResponse.success(
                order,
                "Order status updated successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/v1/orders/{id}/cancel - Cancel order
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable("id") Long orderId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Cancel order ID: {} by user ID: {}", orderId, userDetails.getId());

        OrderResponse order = orderService.cancelOrder(orderId, userDetails.getId());

        ApiResponse<OrderResponse> response = ApiResponse.success(
                order,
                "Order cancelled successfully"
        );

        return ResponseEntity.ok(response);
    }
}
