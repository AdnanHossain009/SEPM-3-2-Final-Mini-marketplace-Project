package com.minimarketplace.mapper;

import com.minimarketplace.dto.response.OrderItemResponse;
import com.minimarketplace.dto.response.OrderResponse;
import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper for CustomerOrder and OrderItem entities to DTOs.
 */
@Component
public class OrderMapper {

    /**
     * Convert CustomerOrder entity to OrderResponse DTO.
     */
    public OrderResponse toResponse(CustomerOrder order) {
        if (order == null) {
            return null;
        }

        return OrderResponse.builder()
                .id(order.getId())
                .buyerId(order.getBuyer() != null ? order.getBuyer().getId() : null)
                .buyerName(order.getBuyer() != null ? order.getBuyer().getFullName() : null)
                .buyerEmail(order.getBuyer() != null ? order.getBuyer().getEmail() : null)
                .orderDate(order.getOrderDate())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .items(order.getOrderItems().stream()
                        .map(this::toOrderItemResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    /**
     * Convert OrderItem entity to OrderItemResponse DTO.
     */
    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        if (item == null) {
            return null;
        }

        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                .productName(item.getProduct() != null ? item.getProduct().getName() : null)
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .build();
    }
}
