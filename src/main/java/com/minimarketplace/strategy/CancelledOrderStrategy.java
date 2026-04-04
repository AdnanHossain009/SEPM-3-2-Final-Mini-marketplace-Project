package com.minimarketplace.strategy;

import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Strategy for CANCELLED order status.
 */
@Component
@Slf4j
public class CancelledOrderStrategy implements OrderStatusStrategy {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }

    @Override
    public boolean canTransitionTo(OrderStatus newStatus) {
        // CANCELLED is a terminal status, no transitions allowed
        return false;
    }

    @Override
    public void onEnterStatus(CustomerOrder order) {
        log.info("Order {} cancelled", order.getId());
        // Additional logic (e.g., refund, restore stock)
    }

    @Override
    public void onExitStatus(CustomerOrder order) {
        log.info("Order {} attempting to exit CANCELLED status (not allowed)", order.getId());
    }

    @Override
    public boolean canBeCancelled() {
        return false; // Already cancelled
    }
}
