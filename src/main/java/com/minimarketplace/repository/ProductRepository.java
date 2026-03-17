package com.minimarketplace.repository;

import com.minimarketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Product entity.
 * Provides database operations for product management.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find all active products.
     */
    List<Product> findByActiveTrue();

    /**
     * Find products by seller ID.
     */
    List<Product> findBySellerId(Long sellerId);

    /**
     * Find products by category ID.
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Search products by name containing keyword (case-insensitive).
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) AND p.active = true")
    List<Product> searchByNameContaining(@Param("keyword") String keyword);

    /**
     * Find products by seller ID and active status.
     */
    List<Product> findBySellerIdAndActive(Long sellerId, boolean active);

    /**
     * Count products by seller.
     */
    long countBySellerId(Long sellerId);
}
