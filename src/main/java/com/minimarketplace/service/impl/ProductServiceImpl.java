package com.minimarketplace.service.impl;

import com.minimarketplace.dto.request.ProductCreateRequest;
import com.minimarketplace.dto.request.ProductUpdateRequest;
import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.entity.Category;
import com.minimarketplace.entity.Product;
import com.minimarketplace.entity.User;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.exception.UnauthorizedOperationException;
import com.minimarketplace.mapper.ProductMapper;
import com.minimarketplace.repository.ProductRepository;
import com.minimarketplace.service.CategoryService;
import com.minimarketplace.service.ProductService;
import com.minimarketplace.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ProductService.
 * Contains business logic for product management with seller authorization.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse createProduct(ProductCreateRequest request, Long sellerId) {
        log.info("Creating product: {} for seller ID: {}", request.getName(), sellerId);

        // Validate seller exists
        User seller = userService.getUserById(sellerId);

        // Validate category if provided
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryService.getCategoryById(request.getCategoryId());
        }

        // Create product entity
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .active(true)
                .seller(seller)
                .category(category)
                .build();

        // Save product
        Product savedProduct = productRepository.save(product);
        log.info("Product created with ID: {}", savedProduct.getId());

        return productMapper.toResponse(savedProduct);
    }

    @Override
    public ProductResponse updateProduct(Long productId, ProductUpdateRequest request, Long sellerId) {
        log.info("Updating product ID: {} by seller ID: {}", productId, sellerId);

        // Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Verify seller owns the product
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedOperationException(
                    "You are not authorized to update this product");
        }

        // Update fields if provided
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryService.getCategoryById(request.getCategoryId());
            product.setCategory(category);
        }

        // Save updated product
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated: {}", updatedProduct.getId());

        return productMapper.toResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long productId, Long sellerId) {
        log.info("Deleting product ID: {} by seller ID: {}", productId, sellerId);

        // Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Verify seller owns the product
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedOperationException(
                    "You are not authorized to delete this product");
        }

        // Delete product
        productRepository.delete(product);
        log.info("Product deleted: {}", productId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsBySeller(Long sellerId) {
        // Validate seller exists
        userService.getUserById(sellerId);

        return productRepository.findBySellerId(sellerId).stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllActiveProducts();
        }

        return productRepository.searchByNameContaining(keyword).stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deactivateProduct(Long productId) {
        log.info("Deactivating product ID: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        product.setActive(false);
        productRepository.save(product);
        log.info("Product deactivated: {}", productId);
    }
}
