package com.minimarketplace.strategy;

import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Strategy for CONFIRMED order status.
 */
@Component
@Slf4j
public class ConfirmedOrderStrategy implements OrderStatusStrategy {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CONFIRMED;
    }

    @Override
    public boolean canTransitionTo(OrderStatus newStatus) {
        // CONFIRMED can transition to SHIPPED or CANCELLED
        return newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
    }

    @Override
    public void onEnterStatus(CustomerOrder order) {
        log.info("Order {} confirmed", order.getId());
        // Additional logic (e.g., notify seller, payment processing)
    }

    @Override
    public void onExitStatus(CustomerOrder order) {
        log.info("Order {} exiting CONFIRMED status", order.getId());
    }

    @Override
    public boolean canBeCancelled() {
        return true;
    }
}
