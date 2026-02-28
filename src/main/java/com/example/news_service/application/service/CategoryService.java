package com.example.news_service.application.service;

import com.example.news_service.application.dto.CategoryRequest.CreateCategoryRequest;
import com.example.news_service.application.dto.CategoryRequest.UpdateCategoryRequest;
import com.example.news_service.application.dto.Response.CategoryResponse;
import com.example.news_service.application.mapper.CategoryMapper;
import com.example.news_service.domain.exception.DomainException;
import com.example.news_service.domain.exception.DuplicateEntityException;
import com.example.news_service.domain.exception.EntityNotFoundException;
import com.example.news_service.domain.model.Category;
import com.example.news_service.domain.repository.ArticleRepository;
import com.example.news_service.domain.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service for Category use cases
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Create a new category
     */
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.info("Creating category: {}", request.getName());

        // Check if category with same name exists
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateEntityException("Category", "name", request.getName());
        }

        // Validate parent if specified
        if (request.getParentId() != null) {
            categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent Category", request.getParentId()));
        }

        // Create category domain entity
        Category category;
        if (request.getParentId() != null) {
            category = Category.createSubCategory(
                    request.getName(),
                    request.getDescription(),
                    request.getParentId()
            );
        } else {
            category = Category.create(request.getName(), request.getDescription());
        }

        // Set display order if specified
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }

        // Save to repository
        Category savedCategory = categoryRepository.save(category);

        log.info("Category created successfully with ID: {}", savedCategory.getId());
        return categoryMapper.toResponse(savedCategory, 0L);
    }

    /**
     * Update an existing category
     */
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request) {
        log.info("Updating category: {}", categoryId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category", categoryId));

        // Update fields
        if (request.getName() != null) {
            // Check if new name conflicts with existing category
            if (!category.getName().equals(request.getName())
                    && categoryRepository.existsByName(request.getName())) {
                throw new DuplicateEntityException("Category", "name", request.getName());
            }
            category.setName(request.getName());
        }

        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }

        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }

        if (request.getActive() != null) {
            if (request.getActive()) {
                category.activate();
            } else {
                category.deactivate();
            }
        }

        Category updatedCategory = categoryRepository.save(category);

        // Get article count
        long articleCount = articleRepository.countByCategoryId(categoryId);

        log.info("Category updated successfully: {}", categoryId);
        return categoryMapper.toResponse(updatedCategory, articleCount);
    }

    /**
     * Get category by ID
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category", id));

        long articleCount = articleRepository.countByCategoryId(id);

        return categoryMapper.toResponse(category, articleCount);
    }

    /**
     * Get category by slug
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new EntityNotFoundException("Category", slug));

        long articleCount = articleRepository.countByCategoryId(category.getId());

        return categoryMapper.toResponse(category, articleCount);
    }

    /**
     * Get all categories
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();

        return categories.stream()
                .map(category -> {
                    long articleCount = articleRepository.countByCategoryId(category.getId());
                    return categoryMapper.toResponse(category, articleCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Get all active categories
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        List<Category> categories = categoryRepository.findAllActive();

        return categories.stream()
                .map(category -> {
                    long articleCount = articleRepository.countByCategoryId(category.getId());
                    return categoryMapper.toResponse(category, articleCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Get root categories (no parent)
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {
        List<Category> categories = categoryRepository.findRootCategories();

        return categories.stream()
                .map(category -> {
                    long articleCount = articleRepository.countByCategoryId(category.getId());
                    return categoryMapper.toResponse(category, articleCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Get subcategories by parent ID
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubcategories(Long parentId) {
        // Validate parent exists
        categoryRepository.findById(parentId)
                .orElseThrow(() -> new EntityNotFoundException("Category", parentId));

        List<Category> subcategories = categoryRepository.findByParentId(parentId);

        return subcategories.stream()
                .map(category -> {
                    long articleCount = articleRepository.countByCategoryId(category.getId());
                    return categoryMapper.toResponse(category, articleCount);
                })
                .collect(Collectors.toList());
    }

    /**
     * Delete a category
     */
    @Transactional
    public void deleteCategory(Long categoryId) {
        log.info("Deleting category: {}", categoryId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category", categoryId));

        // Check if category has articles
        long articleCount = articleRepository.countByCategoryId(categoryId);
        if (articleCount > 0) {
            throw new DomainException("Cannot delete category with existing articles. " +
                    "Please reassign or delete articles first.");
        }

        // Check if category has subcategories
        List<Category> subcategories = categoryRepository.findByParentId(categoryId);
        if (!subcategories.isEmpty()) {
            throw new DomainException("Cannot delete category with subcategories. " +
                    "Please delete subcategories first.");
        }

        categoryRepository.deleteById(categoryId);

        log.info("Category deleted successfully: {}", categoryId);
    }
}