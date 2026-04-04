package com.minimarketplace.service;

import com.minimarketplace.entity.Category;

import java.util.List;

/**
 * Service interface for category management.
 */
public interface CategoryService {

    /**
     * Get category by ID.
     */
    Category getCategoryById(Long categoryId);

    /**
     * Get all categories.
     */
    List<Category> getAllCategories();

    /**
     * Create a new category.
     */
    Category createCategory(String name, String description);
}
