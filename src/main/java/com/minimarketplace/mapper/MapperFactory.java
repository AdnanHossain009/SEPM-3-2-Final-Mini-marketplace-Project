package com.minimarketplace.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Factory Pattern implementation for obtaining mapper instances.
 * Provides centralized access to all mappers in the system.
 */
@Component
@RequiredArgsConstructor
public class MapperFactory {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    /**
     * Get UserMapper instance.
     */
    public UserMapper getUserMapper() {
        return userMapper;
    }

    /**
     * Get ProductMapper instance.
     */
    public ProductMapper getProductMapper() {
        return productMapper;
    }

    /**
     * Get OrderMapper instance.
     */
    public OrderMapper getOrderMapper() {
        return orderMapper;
    }

    /**
     * Get mapper by type (demonstrates factory pattern).
     */
    @SuppressWarnings("unchecked")
    public <T> T getMapper(Class<T> mapperClass) {
        if (mapperClass.equals(UserMapper.class)) {
            return (T) userMapper;
        } else if (mapperClass.equals(ProductMapper.class)) {
            return (T) productMapper;
        } else if (mapperClass.equals(OrderMapper.class)) {
            return (T) orderMapper;
        }
        throw new IllegalArgumentException("Unknown mapper type: " + mapperClass.getName());
    }
}
