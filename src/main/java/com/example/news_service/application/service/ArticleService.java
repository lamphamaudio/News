package com.example.news_service.application.service;


import com.example.news_service.application.dto.ArticleRequest.ArticleSearchRequest;
import com.example.news_service.application.dto.ArticleRequest.CreateArticleRequest;
import com.example.news_service.application.dto.ArticleRequest.UpdateArticleRequest;
import com.example.news_service.application.dto.Response.ArticleResponse;
import com.example.news_service.application.dto.Response.ArticleSummaryResponse;
import com.example.news_service.application.dto.Response.PageResponse;
import com.example.news_service.application.mapper.ArticleMapper;
import com.example.news_service.domain.exception.DomainException;
import com.example.news_service.domain.exception.EntityNotFoundException;
import com.example.news_service.domain.exception.UnauthorizedException;
import com.example.news_service.domain.model.Article;
import com.example.news_service.domain.repository.ArticleRepository;
import com.example.news_service.domain.repository.CategoryRepository;
import com.example.news_service.domain.repository.Pageable;
import com.example.news_service.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service for Article use cases
 * Orchestrates business logic between domain and infrastructure layers
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ArticleMapper articleMapper;

    /**
     * Create a new article (draft)
     */
    @Transactional
    public ArticleResponse createArticle(CreateArticleRequest request, Long authorId) {
        log.info("Creating article: {} by user: {}", request.getTitle(), authorId);

        // Validate author exists
        userRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("User", authorId));

        // Validate category exists
        categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category", request.getCategoryId()));

        // Create domain entity
        Article article = Article.create(
                request.getTitle(),
                request.getContent(),
                request.getSummary(),
                authorId,
                request.getCategoryId()
        );

        // Set optional fields
        if (request.getThumbnailUrl() != null) {
            article.setThumbnailUrl(request.getThumbnailUrl());
        }

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            article.setTags(request.getTags());
        }

        // Save to repository
        Article savedArticle = articleRepository.save(article);

        log.info("Article created successfully with ID: {}", savedArticle.getId());
        return articleMapper.toResponse(savedArticle);
    }

    /**
     * Update an existing article
     */
    @Transactional
    public ArticleResponse updateArticle(Long articleId, UpdateArticleRequest request, Long currentUserId) {
        log.info("Updating article: {} by user: {}", articleId, currentUserId);

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article", articleId));

        // Check authorization
        validateArticleOwnership(article, currentUserId);

        // Check if article can be edited
        if (!article.canBeEdited()) {
            throw new DomainException("Archived articles cannot be edited");
        }

        // Update fields
        if (request.getTitle() != null) {
            article.setTitle(request.getTitle());
        }

        if (request.getContent() != null) {
            article.setContent(request.getContent());
        }

        if (request.getSummary() != null) {
            article.setSummary(request.getSummary());
        }

        if (request.getCategoryId() != null) {
            categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category", request.getCategoryId()));
            article.setCategory(request.getCategoryId());
        }

        if (request.getThumbnailUrl() != null) {
            article.setThumbnailUrl(request.getThumbnailUrl());
        }

        if (request.getTags() != null) {
            article.setTags(request.getTags());
        }

        Article updatedArticle = articleRepository.save(article);

        log.info("Article updated successfully: {}", articleId);
        return articleMapper.toResponse(updatedArticle);
    }

    /**
     * Get article by ID
     */
    @Transactional(readOnly = true)
    public ArticleResponse getArticleById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Article", id));

        return articleMapper.toResponse(article);
    }

    /**
     * Get article by slug (public view - increment view count)
     */
    @Transactional
    public ArticleResponse getArticleBySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new EntityNotFoundException("Article", slug));

        // Only show published articles to public
        if (!article.isPublished()) {
            throw new DomainException("Article is not published yet");
        }

        // Increment view count
        article.incrementViewCount();
        articleRepository.save(article);

        return articleMapper.toResponse(article);
    }

    /**
     * Get all published articles with pagination
     */
    @Transactional(readOnly = true)
    public PageResponse<ArticleSummaryResponse> getPublishedArticles(int page, int size) {
        Pageable pageable = Pageable.of(page, size);
        var articlesPage = articleRepository.findPublishedArticles(pageable);

        List<ArticleSummaryResponse> content = articlesPage.getContent().stream()
                .map(articleMapper::toSummaryResponse)
                .collect(Collectors.toList());

        return PageResponse.<ArticleSummaryResponse>builder()
                .content(content)
                .pageNumber(articlesPage.getPageNumber())
                .pageSize(articlesPage.getPageSize())
                .totalElements(articlesPage.getTotalElements())
                .totalPages(articlesPage.getTotalPages())
                .hasNext(articlesPage.hasNext())
                .hasPrevious(articlesPage.hasPrevious())
                .first(articlesPage.getPageNumber() == 0)
                .last(!articlesPage.hasNext())
                .build();
    }

    /**
     * Search articles
     */
    @Transactional(readOnly = true)
    public PageResponse<ArticleSummaryResponse> searchArticles(ArticleSearchRequest request) {
        Pageable pageable = Pageable.of(request.getPage(), request.getSize());

        var articlesPage = articleRepository.search(request.getKeyword(), pageable);

        List<ArticleSummaryResponse> content = articlesPage.getContent().stream()
                .map(articleMapper::toSummaryResponse)
                .collect(Collectors.toList());

        return PageResponse.<ArticleSummaryResponse>builder()
                .content(content)
                .pageNumber(articlesPage.getPageNumber())
                .pageSize(articlesPage.getPageSize())
                .totalElements(articlesPage.getTotalElements())
                .totalPages(articlesPage.getTotalPages())
                .hasNext(articlesPage.hasNext())
                .hasPrevious(articlesPage.hasPrevious())
                .first(articlesPage.getPageNumber() == 0)
                .last(!articlesPage.hasNext())
                .build();
    }

    /**
     * Get articles by category
     */
    @Transactional(readOnly = true)
    public PageResponse<ArticleSummaryResponse> getArticlesByCategory(Long categoryId, int page, int size) {
        // Validate category exists
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category", categoryId));

        Pageable pageable = Pageable.of(page, size);
        var articlesPage = articleRepository.findByCategoryId(categoryId, pageable);

        List<ArticleSummaryResponse> content = articlesPage.getContent().stream()
                .map(articleMapper::toSummaryResponse)
                .collect(Collectors.toList());

        return PageResponse.<ArticleSummaryResponse>builder()
                .content(content)
                .pageNumber(articlesPage.getPageNumber())
                .pageSize(articlesPage.getPageSize())
                .totalElements(articlesPage.getTotalElements())
                .totalPages(articlesPage.getTotalPages())
                .hasNext(articlesPage.hasNext())
                .hasPrevious(articlesPage.hasPrevious())
                .first(articlesPage.getPageNumber() == 0)
                .last(!articlesPage.hasNext())
                .build();
    }

    /**
     * Get trending articles
     */
    @Transactional(readOnly = true)
    public List<ArticleSummaryResponse> getTrendingArticles(int limit) {
        List<Article> trendingArticles = articleRepository.findTrendingArticles(limit);

        return trendingArticles.stream()
                .map(articleMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Publish an article
     */
    @Transactional
    public ArticleResponse publishArticle(Long articleId, Long currentUserId) {
        log.info("Publishing article: {} by user: {}", articleId, currentUserId);

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article", articleId));

        validateArticleOwnership(article, currentUserId);

        article.publish();
        Article publishedArticle = articleRepository.save(article);

        log.info("Article published successfully: {}", articleId);
        return articleMapper.toResponse(publishedArticle);
    }

    /**
     * Unpublish an article
     */
    @Transactional
    public ArticleResponse unpublishArticle(Long articleId, Long currentUserId) {
        log.info("Unpublishing article: {} by user: {}", articleId, currentUserId);

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article", articleId));

        validateArticleOwnership(article, currentUserId);

        article.unpublish();
        Article unpublishedArticle = articleRepository.save(article);

        log.info("Article unpublished successfully: {}", articleId);
        return articleMapper.toResponse(unpublishedArticle);
    }

    /**
     * Delete an article
     */
    @Transactional
    public void deleteArticle(Long articleId, Long currentUserId) {
        log.info("Deleting article: {} by user: {}", articleId, currentUserId);

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new EntityNotFoundException("Article", articleId));

        validateArticleOwnership(article, currentUserId);

        articleRepository.deleteById(articleId);

        log.info("Article deleted successfully: {}", articleId);
    }

    /**
     * Validate that current user owns the article or is admin
     */
    private void validateArticleOwnership(Article article, Long currentUserId) {
        var currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User", currentUserId));

        if (!article.getAuthorId().equals(currentUserId) && !currentUser.isAdmin()) {
            throw new UnauthorizedException("You don't have permission to modify this article");
        }
    }
}