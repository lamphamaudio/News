package com.example.news_service.domain.repository;

import com.example.news_service.domain.model.Article;
import com.example.news_service.domain.model.ArticleStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Article (Port in Clean Architecture)
 * Infrastructure layer will implement this
 */
public interface ArticleRepository {

    /**
     * Save an article (create or update)
     */
    Article save(Article article);

    /**
     * Find article by ID
     */
    Optional<Article> findById(Long id);

    /**
     * Find article by slug
     */
    Optional<Article> findBySlug(String slug);

    /**
     * Find all articles with pagination
     */
    Page<Article> findAll(Pageable pageable);

    /**
     * Find articles by status
     */
    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);

    /**
     * Find articles by category
     */
    Page<Article> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Find articles by author
     */
    Page<Article> findByAuthorId(Long authorId, Pageable pageable);

    /**
     * Find articles by tag
     */
    Page<Article> findByTag(String tag, Pageable pageable);

    /**
     * Search articles by title or content
     */
    Page<Article> search(String keyword, Pageable pageable);

    /**
     * Find published articles ordered by publication date
     */
    Page<Article> findPublishedArticles(Pageable pageable);

    /**
     * Find trending articles (most viewed in recent period)
     */
    List<Article> findTrendingArticles(int limit);

    /**
     * Delete article by ID
     */
    void deleteById(Long id);

    /**
     * Check if article exists by slug
     */
    boolean existsBySlug(String slug);

    /**
     * Count articles by author
     */
    long countByAuthorId(Long authorId);

    /**
     * Count articles by category
     */
    long countByCategoryId(Long categoryId);
}