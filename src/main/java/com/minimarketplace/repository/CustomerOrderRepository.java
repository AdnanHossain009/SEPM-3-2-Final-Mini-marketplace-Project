package com.minimarketplace.repository;

import com.minimarketplace.entity.CustomerOrder;
import com.minimarketplace.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for CustomerOrder entity.
 * Provides database operations for order management.
 */
@Repository
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    /**
     * Find orders by buyer ID.
     */
    List<CustomerOrder> findByBuyerId(Long buyerId);

    /**
     * Find orders by status.
     */
    List<CustomerOrder> findByStatus(OrderStatus status);

    /**
     * Find orders by buyer ID and status.
     */
    List<CustomerOrder> findByBuyerIdAndStatus(Long buyerId, OrderStatus status);

    /**
     * Find orders containing products from a specific seller.
     */
    @Query("SELECT DISTINCT o FROM CustomerOrder o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller.id = :sellerId")
    List<CustomerOrder> findOrdersBySellerId(@Param("sellerId") Long sellerId);

    /**
     * Count orders by buyer.
     */
    long countByBuyerId(Long buyerId);
}
