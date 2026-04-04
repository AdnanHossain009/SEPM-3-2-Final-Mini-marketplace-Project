package com.minimarketplace.mapper;

import com.minimarketplace.dto.response.ProductResponse;
import com.minimarketplace.entity.Product;
import org.springframework.stereotype.Component;

/**
 * Mapper for Product entity to DTOs.
 */
@Component
public class ProductMapper {

    /**
     * Convert Product entity to ProductResponse DTO.
     */
    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .active(product.getActive())
                .sellerId(product.getSeller() != null ? product.getSeller().getId() : null)
                .sellerName(product.getSeller() != null ? product.getSeller().getFullName() : null)
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
