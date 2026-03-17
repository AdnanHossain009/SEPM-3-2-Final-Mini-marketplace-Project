package com.minimarketplace.service.impl;

import com.minimarketplace.entity.Category;
import com.minimarketplace.exception.DuplicateResourceException;
import com.minimarketplace.exception.ResourceNotFoundException;
import com.minimarketplace.repository.CategoryRepository;
import com.minimarketplace.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of CategoryService.
 * Contains business logic for category management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public Category getCategoryById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category createCategory(String name, String description) {
        log.info("Creating category: {}", name);

        // Check if category already exists
        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException("Category", "name", name);
        }

        Category category = Category.builder()
                .name(name)
                .description(description)
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created with ID: {}", savedCategory.getId());

        return savedCategory;
    }
}
