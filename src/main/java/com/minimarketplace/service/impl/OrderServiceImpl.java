package com.minimarketplace.service.impl;

import com.minimarketplace.dto.request.OrderCreateRequest;
import com.minimarketplace.dto.request.OrderItemRequest;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.entity.OrderItem;
import com.minimarketplace.entity.Product;
import com.minimarketplace.entity.User;
import com.minimarketplace.enums.OrderStatus;
import com.minimarketplace.exception.InsufficientStockException;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.exception.UnauthorizedOperationException;
import com.minimarketplace.mapper.OrderMapper;
import com.minimarketplace.repository.CustomerOrderRepository;
import com.minimarketplace.repository.ProductRepository;
import com.minimarketplace.service.OrderService;
import com.minimarketplace.service.UserService;
import com.minimarketplace.strategy.OrderStatusStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of OrderService.
 * Contains business logic for order management with stock validation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final List<OrderStatusStrategy> orderStatusStrategies;

    @Override
    public OrderResponse placeOrder(OrderCreateRequest request, Long buyerId) {
        log.info("Placing order for buyer ID: {}", buyerId);

        // Validate buyer exists
        User buyer = userService.getUserById(buyerId);

        // Validate all products and check stock
        List<OrderItemRequest> itemRequests = request.getItems();
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // Create order
        CustomerOrder order = CustomerOrder.builder()
                .buyer(buyer)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        // Process each order item
        for (OrderItemRequest itemRequest : itemRequests) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product", "id", itemRequest.getProductId()));

            // Check stock availability
            if (!product.isAvailable(itemRequest.getQuantity())) {
                throw new InsufficientStockException(
                        product.getName(),
                        itemRequest.getQuantity(),
                        product.getStockQuantity());
            }

            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            orderItem.calculateSubtotal();

            // Reduce product stock
            product.reduceStock(itemRequest.getQuantity());
            productRepository.save(product);

            // Add to order
            order.addOrderItem(orderItem);
        }

        // Calculate total
        order.calculateTotalAmount();

        // Save order
        CustomerOrder savedOrder = orderRepository.save(order);
        log.info("Order placed successfully with ID: {}", savedOrder.getId());

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long userId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Check if user has permission to view this order
        // User can view if they are the buyer or if any product in order belongs to them as seller
        boolean isBuyer = order.getBuyer().getId().equals(userId);
        boolean isSeller = order.getOrderItems().stream()
                .anyMatch(item -> item.getProduct().getSeller().getId().equals(userId));

        if (!isBuyer && !isSeller) {
            throw new UnauthorizedOperationException("You are not authorized to view this order");
        }

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByBuyer(Long buyerId) {
        // Validate buyer exists
        userService.getUserById(buyerId);

        return orderRepository.findByBuyerId(buyerId).stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersBySeller(Long sellerId) {
        // Validate seller exists
        userService.getUserById(sellerId);

        return orderRepository.findOrdersBySellerId(sellerId).stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order ID: {} to status: {}", orderId, newStatus);

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Validate state transition using strategy pattern
        OrderStatus currentStatus = order.getStatus();
        OrderStatusStrategy strategy = getStrategyForStatus(currentStatus);

        if (!strategy.canTransitionTo(newStatus)) {
            throw new IllegalArgumentException(
                    String.format("Cannot transition from %s to %s", currentStatus, newStatus));
        }

        // Execute transition
        strategy.onExitStatus(order);
        order.setStatus(newStatus);
        OrderStatusStrategy newStrategy = getStrategyForStatus(newStatus);
        newStrategy.onEnterStatus(order);

        CustomerOrder updatedOrder = orderRepository.save(order);
        log.info("Order status updated: {}", updatedOrder.getId());

        return orderMapper.toResponse(updatedOrder);
    }

    @Override
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        log.info("Cancelling order ID: {} by user ID: {}", orderId, userId);

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Verify user is the buyer
        if (!order.getBuyer().getId().equals(userId)) {
            throw new UnauthorizedOperationException("Only the buyer can cancel their order");
        }

        // Check if order can be cancelled
        if (!order.canBeCancelled()) {
            throw new IllegalArgumentException(
                    "Order cannot be cancelled in current status: " + order.getStatus());
        }

        // Restore product stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }

        // Update order status
        order.setStatus(OrderStatus.CANCELLED);
        CustomerOrder cancelledOrder = orderRepository.save(order);
        log.info("Order cancelled: {}", cancelledOrder.getId());

        return orderMapper.toResponse(cancelledOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Helper method to get strategy for a given status
    private OrderStatusStrategy getStrategyForStatus(OrderStatus status) {
        return orderStatusStrategies.stream()
                .filter(strategy -> strategy.getStatus() == status)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No strategy found for status: " + status));
    }
}
