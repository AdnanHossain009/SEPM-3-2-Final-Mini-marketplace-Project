package com.minimarketplace.strategy;

import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.enums.OrderStatus;

/**
 * Strategy Pattern interface for order status transitions.
 * Each order status has its own strategy for allowed transitions and operations.
 */
public interface OrderStatusStrategy {

    /**
     * Get the order status this strategy handles.
     */
    OrderStatus getStatus();

    /**
     * Check if transition to new status is allowed.
     */
    boolean canTransitionTo(OrderStatus newStatus);

    /**
     * Execute actions when order enters this status.
     */
    void onEnterStatus(CustomerOrder order);

    /**
     * Execute actions when order leaves this status.
     */
    void onExitStatus(CustomerOrder order);

    /**
     * Check if order can be cancelled from this status.
     */
    boolean canBeCancelled();
}
