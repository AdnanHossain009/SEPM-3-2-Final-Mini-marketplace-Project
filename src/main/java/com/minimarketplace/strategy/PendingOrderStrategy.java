package com.minimarketplace.strategy;

import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Strategy for PENDING order status.
 */
@Component
@Slf4j
public class PendingOrderStrategy implements OrderStatusStrategy {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PENDING;
    }

    @Override
    public boolean canTransitionTo(OrderStatus newStatus) {
        // PENDING can transition to CONFIRMED or CANCELLED
        return newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
    }

    @Override
    public void onEnterStatus(CustomerOrder order) {
        log.info("Order {} entered PENDING status", order.getId());
        // Additional logic when order becomes pending (e.g., reserve stock)
    }

    @Override
    public void onExitStatus(CustomerOrder order) {
        log.info("Order {} exiting PENDING status", order.getId());
    }

    @Override
    public boolean canBeCancelled() {
        return true;
    }
}
