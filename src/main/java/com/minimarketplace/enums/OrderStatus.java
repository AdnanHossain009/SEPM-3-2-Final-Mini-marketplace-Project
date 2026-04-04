package com.minimarketplace.enums;

/**
 * Enumeration for order status lifecycle.
 * Implements state pattern for order processing.
 */
public enum OrderStatus {
    PENDING,      // Order placed but not confirmed
    CONFIRMED,    // Order confirmed and being processed
    SHIPPED,      // Order shipped to customer
    DELIVERED,    // Order delivered successfully
    CANCELLED     // Order cancelled by buyer or admin
}
