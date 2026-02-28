package com.example.news_service.domain.repository;

import com.example.news_service.domain.model.Category;
import java.util.Optional;
import java.util.List;

/**
 * Output Port interface for Category persistence.
 */
public interface CategoryRepository {
    Category save(Category category);

    Optional<Category> findById(Long id);

    Optional<Category> findByName(String name);

    Optional<Category> findBySlug(String slug);

    List<Category> findAll();

    List<Category> findAllActive();

    List<Category> findRootCategories();

    List<Category> findByParentId(Long parentId);

    void deleteById(Long id);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}
