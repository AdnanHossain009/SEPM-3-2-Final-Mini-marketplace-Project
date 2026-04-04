package com.minimarketplace.service;

import com.minimarketplace.dto.request.ProductCreateRequest;
import com.minimarketplace.dto.request.ProductUpdateRequest;
import com.minimarketplace.dto.response.ProductResponse;

import java.util.List;

/**
 * Service interface for product management operations.
 */
public interface ProductService {

    /**
     * Create a new product (seller only).
     */
    ProductResponse createProduct(ProductCreateRequest request, Long sellerId);

    /**
     * Update an existing product (seller only, own products).
     */
    ProductResponse updateProduct(Long productId, ProductUpdateRequest request, Long sellerId);

    /**
     * Delete a product (seller only, own products).
     */
    void deleteProduct(Long productId, Long sellerId);

    /**
     * Get product by ID.
     */
    ProductResponse getProductById(Long productId);

    /**
     * Get all active products.
     */
    List<ProductResponse> getAllActiveProducts();

    /**
     * Get products by seller ID.
     */
    List<ProductResponse> getProductsBySeller(Long sellerId);

    /**
     * Search products by name.
     */
    List<ProductResponse> searchProducts(String keyword);

    /**
     * Deactivate product (admin or seller).
     */
    void deactivateProduct(Long productId);
}
