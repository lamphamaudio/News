package com.example.news_service.infrastructure.persistence.adapter;

import com.example.news_service.domain.model.Article;
import com.example.news_service.domain.model.ArticleStatus;
import com.example.news_service.domain.repository.ArticleRepository;
import com.example.news_service.domain.repository.Page;
import com.example.news_service.domain.repository.PageImpl;
import com.example.news_service.domain.repository.Pageable;
import com.example.news_service.infrastructure.persistence.jpa.entity.ArticleEntity;
import com.example.news_service.infrastructure.persistence.jpa.mapper.EntityMapper;
import com.example.news_service.infrastructure.persistence.jpa.repository.JpaArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ArticleRepositoryAdapter implements ArticleRepository {

    private final JpaArticleRepository jpaRepository;
    private final EntityMapper entityMapper;

    @Override
    public Article save(Article article) {
        ArticleEntity entity;
        if (article.getId() == null) {
            entity = entityMapper.toEntity(article);
        } else {
            entity = jpaRepository.findById(article.getId())
                    .orElseGet(() -> entityMapper.toEntity(article));
            entityMapper.updateEntity(entity, article);
        }

        ArticleEntity saved = jpaRepository.save(entity);
        return entityMapper.toDomain(saved);
    }

    @Override
    public Optional<Article> findById(Long id) {
        return jpaRepository.findById(id)
                .map(entityMapper::toDomain);
    }

    @Override
    public Optional<Article> findBySlug(String slug) {
        return jpaRepository.findBySlug(slug)
                .map(entityMapper::toDomain);
    }

    @Override
    public Page<Article> findAll(Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findAll(springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> findByStatus(ArticleStatus status, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        ArticleStatus statusEntity = ArticleStatus.valueOf(status.name());
        var page = jpaRepository.findByStatus(statusEntity, springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> findByCategoryId(Long categoryId, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findByCategoryId(categoryId, springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> findByAuthorId(Long authorId, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findByAuthorId(authorId, springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> findByTag(String tag, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findByTag(tag, springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> search(String keyword, Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.search(keyword, springPageable);
        return convertToPage(page);
    }

    @Override
    public Page<Article> findPublishedArticles(Pageable pageable) {
        var springPageable = toSpringPageable(pageable);
        var page = jpaRepository.findPublishedArticles(springPageable);
        return convertToPage(page);
    }

    @Override
    public List<Article> findTrendingArticles(int limit) {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        var springPageable = org.springframework.data.domain.PageRequest.of(0, limit);

        return jpaRepository.findTrendingArticles(since, springPageable).stream()
                .map(entityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return jpaRepository.existsBySlug(slug);
    }

    @Override
    public long countByAuthorId(Long authorId) {
        return jpaRepository.countByAuthorId(authorId);
    }

    @Override
    public long countByCategoryId(Long categoryId) {
        return jpaRepository.countByCategoryId(categoryId);
    }

    private Page<Article> convertToPage(org.springframework.data.domain.Page<ArticleEntity> page) {
        return new PageImpl<>(
                page.getContent().stream()
                        .map(entityMapper::toDomain)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    private org.springframework.data.domain.Pageable toSpringPageable(Pageable pageable) {
        return org.springframework.data.domain.PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize());
    }
}