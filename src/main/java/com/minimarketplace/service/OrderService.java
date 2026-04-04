package com.minimarketplace.service;

import com.minimarketplace.dto.request.OrderCreateRequest;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.enums.OrderStatus;

import java.util.List;

/**
 * Service interface for order management operations.
 */
public interface OrderService {

    /**
     * Place a new order (buyer only).
     */
    OrderResponse placeOrder(OrderCreateRequest request, Long buyerId);

    /**
     * Get order by ID.
     */
    OrderResponse getOrderById(Long orderId, Long userId);

    /**
     * Get all orders for a buyer.
     */
    List<OrderResponse> getOrdersByBuyer(Long buyerId);

    /**
     * Get all orders containing products from a seller.
     */
    List<OrderResponse> getOrdersBySeller(Long sellerId);

    /**
     * Update order status (admin only).
     */
    OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus);

    /**
     * Cancel an order (buyer or admin).
     */
    OrderResponse cancelOrder(Long orderId, Long userId);

    /**
     * Get all orders (admin only).
     */
    List<OrderResponse> getAllOrders();
}
