package com.minimarketplace.controller.api;

import com.minimarketplace.dto.request.ProductCreateRequest;
import com.minimarketplace.dto.request.ProductUpdateRequest;
import com.minimarketplace.dto.response.ApiResponse;
import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.security.CustomUserDetails;
import com.minimarketplace.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product management endpoints.
 * Handles CRUD operations for products.
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * GET /api/v1/products - Get all active products
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(
            @RequestParam(required = false) String search) {
        log.info("Get all products request received");

        List<ProductResponse> products;
        if (search != null && !search.trim().isEmpty()) {
            products = productService.searchProducts(search);
        } else {
            products = productService.getAllActiveProducts();
        }

        ApiResponse<List<ProductResponse>> response = ApiResponse.success(
                products,
                "Products retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/{id} - Get product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @PathVariable("id") Long productId) {
        log.info("Get product by ID: {}", productId);

        ProductResponse product = productService.getProductById(productId);

        ApiResponse<ProductResponse> response = ApiResponse.success(
                product,
                "Product retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/v1/products - Create a new product (SELLER only)
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Create product request received from seller ID: {}", userDetails.getId());

        ProductResponse product = productService.createProduct(request, userDetails.getId());

        ApiResponse<ProductResponse> response = ApiResponse.created(
                product,
                "Product created successfully"
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * PUT /api/v1/products/{id} - Update product (SELLER only, own products)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable("id") Long productId,
            @Valid @RequestBody ProductUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Update product ID: {} by seller ID: {}", productId, userDetails.getId());

        ProductResponse product = productService.updateProduct(
                productId,
                request,
                userDetails.getId()
        );

        ApiResponse<ProductResponse> response = ApiResponse.success(
                product,
                "Product updated successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/v1/products/{id} - Delete product (SELLER only, own products)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteProduct(
            @PathVariable("id") Long productId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Delete product ID: {} by seller ID: {}", productId, userDetails.getId());

        productService.deleteProduct(productId, userDetails.getId());

        ApiResponse<Object> response = ApiResponse.success(
                null,
                "Product deleted successfully"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/seller/{sellerId} - Get products by seller
     */
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsBySeller(
            @PathVariable("sellerId") Long sellerId) {
        log.info("Get products for seller ID: {}", sellerId);

        List<ProductResponse> products = productService.getProductsBySeller(sellerId);

        ApiResponse<List<ProductResponse>> response = ApiResponse.success(
                products,
                "Seller products retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }
}
