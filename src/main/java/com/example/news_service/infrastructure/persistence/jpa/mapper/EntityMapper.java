package com.example.news_service.infrastructure.persistence.jpa.mapper;

import com.example.news_service.domain.model.Article;
import com.example.news_service.domain.model.Category;
import com.example.news_service.domain.model.User;
import com.example.news_service.infrastructure.persistence.jpa.entity.ArticleEntity;
import com.example.news_service.infrastructure.persistence.jpa.entity.CategoryEntity;
import com.example.news_service.infrastructure.persistence.jpa.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

/**
 * Mapper to convert between JPA entities and Domain models
 * Using manual mapping to maintain clean architecture boundaries
 */
@Component
public class EntityMapper {

    // ==================== User Mapping ====================

    public User toDomain(UserEntity entity) {
        if (entity == null) return null;

        try {
            User user = User.class.getDeclaredConstructor().newInstance();
            setField(user, "id", entity.getId());
            setField(user, "username", entity.getUsername());
            setField(user, "email", entity.getEmail());
            setField(user, "password", entity.getPassword());
            setField(user, "fullName", entity.getFullName());
            setField(user, "avatarUrl", entity.getAvatarUrl());
            setField(user, "role", entity.getRole());
            setField(user, "status",entity.getStatus());
            setField(user, "createdAt", entity.getCreatedAt());
            setField(user, "updatedAt", entity.getUpdatedAt());
            setField(user, "version", entity.getVersion());

            return user;
        } catch (Exception e) {
            throw new RuntimeException("Failed to map UserEntity to User", e);
        }
    }

    public UserEntity toEntity(User user) {
        if (user == null) return null;

        return UserEntity.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }

    public void updateEntity(UserEntity entity, User user) {
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setPassword(user.getPassword());
        entity.setFullName(user.getFullName());
        entity.setAvatarUrl(user.getAvatarUrl());
        entity.setRole(user.getRole());
        entity.setStatus(user.getStatus());
    }

    // ==================== Article Mapping ====================

    public Article toDomain(ArticleEntity entity) {
        if (entity == null) return null;

        try {
            Article article = Article.class.getDeclaredConstructor().newInstance();
            setField(article, "id", entity.getId());
            setField(article, "title", entity.getTitle());
            setField(article, "slug", entity.getSlug());
            setField(article, "summary", entity.getSummary());
            setField(article, "content", entity.getContent());
            setField(article, "thumbnailUrl", entity.getThumbnailUrl());
            setField(article, "authorId", entity.getAuthorId());
            setField(article, "categoryId", entity.getCategoryId());
            setField(article, "status", entity.getStatus());
            setField(article, "publishedAt", entity.getPublishedAt());
            setField(article, "viewCount", entity.getViewCount());
            setField(article, "tags", entity.getTags());
            setField(article, "createdAt", entity.getCreatedAt());
            setField(article, "updatedAt", entity.getUpdatedAt());
            setField(article, "version", entity.getVersion());

            return article;
        } catch (Exception e) {
            throw new RuntimeException("Failed to map ArticleEntity to Article", e);
        }
    }

    public ArticleEntity toEntity(Article article) {
        if (article == null) return null;

        return ArticleEntity.builder()
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary())
                .content(article.getContent())
                .thumbnailUrl(article.getThumbnailUrl())
                .authorId(article.getAuthorId())
                .categoryId(article.getCategoryId())
                .status(article.getStatus())
                .publishedAt(article.getPublishedAt())
                .viewCount(article.getViewCount())
                .tags(article.getTags())
                .build();
    }

    public void updateEntity(ArticleEntity entity, Article article) {
        entity.setTitle(article.getTitle());
        entity.setSlug(article.getSlug());
        entity.setSummary(article.getSummary());
        entity.setContent(article.getContent());
        entity.setThumbnailUrl(article.getThumbnailUrl());
        entity.setCategoryId(article.getCategoryId());
        entity.setStatus(article.getStatus());
        entity.setPublishedAt(article.getPublishedAt());
        entity.setViewCount(article.getViewCount());
        entity.setTags(article.getTags());
    }

    // ==================== Category Mapping ====================

    public Category toDomain(CategoryEntity entity) {
        if (entity == null) return null;

        try {
            Category category = Category.class.getDeclaredConstructor().newInstance();
            setField(category, "id", entity.getId());
            setField(category, "name", entity.getName());
            setField(category, "slug", entity.getSlug());
            setField(category, "description", entity.getDescription());
            setField(category, "parentId", entity.getParentId());
            setField(category, "displayOrder", entity.getDisplayOrder());
            setField(category, "active", entity.getActive());
            setField(category, "createdAt", entity.getCreatedAt());
            setField(category, "updatedAt", entity.getUpdatedAt());
            setField(category, "version", entity.getVersion());

            return category;
        } catch (Exception e) {
            throw new RuntimeException("Failed to map CategoryEntity to Category", e);
        }
    }

    public CategoryEntity toEntity(Category category) {
        if (category == null) return null;

        return CategoryEntity.builder()
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .parentId(category.getParentId())
                .displayOrder(category.getDisplayOrder())
                .active(category.isActive())
                .build();
    }

    public void updateEntity(CategoryEntity entity, Category category) {
        entity.setName(category.getName());
        entity.setSlug(category.getSlug());
        entity.setDescription(category.getDescription());
        entity.setDisplayOrder(category.getDisplayOrder());
        entity.setActive(category.isActive());
    }

    // ==================== Helper Methods ====================

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            if (clazz.getSuperclass() != null) {
                return findField(clazz.getSuperclass(), fieldName);
            }
            throw e;
        }
    }
}