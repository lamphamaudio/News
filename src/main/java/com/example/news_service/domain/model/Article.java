package com.example.news_service.domain.model;

import com.example.news_service.domain.exception.DomainException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Article domain entity
 * Represents a news article with business rules
 */
@Getter
public class Article extends BaseEntity {

    private String title;
    private String slug;
    private String summary;
    private String content;
    private String thumbnailUrl;
    private Long authorId;
    private Long categoryId;
    private ArticleStatus status;
    private LocalDateTime publishedAt;
    private Long viewCount;
    private List<String> tags;

    // Private constructor
    private Article() {
        super();
        this.viewCount = 0L;
        this.tags = new ArrayList<>();
    }

    /**
     * Factory method to create a new article
     */
    public static Article create(String title, String content, String summary, Long authorId, Long categoryId) {
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setSummary(summary);
        article.authorId = authorId;
        article.categoryId = categoryId;
        article.status = ArticleStatus.DRAFT;
        article.slug = generateSlug(title);
        return article;
    }

    // Business logic methods

    public void setTitle(String title) {
        validateTitle(title);
        this.title = title;
        this.slug = generateSlug(title);
        markAsUpdated();
    }

    public void setContent(String content) {
        validateContent(content);
        this.content = content;
        markAsUpdated();
    }

    public void setSummary(String summary) {
        if (summary != null && summary.length() > 500) {
            throw new DomainException("Summary cannot exceed 500 characters");
        }
        this.summary = summary;
        markAsUpdated();
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
        markAsUpdated();
    }

    public void setCategory(Long categoryId) {
        if (categoryId == null) {
            throw new DomainException("Category is required");
        }
        this.categoryId = categoryId;
        markAsUpdated();
    }

    public void addTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new DomainException("Tag cannot be empty");
        }
        String normalizedTag = tag.trim().toLowerCase();
        if (!this.tags.contains(normalizedTag)) {
            this.tags.add(normalizedTag);
            markAsUpdated();
        }
    }

    public void removeTag(String tag) {
        this.tags.remove(tag.trim().toLowerCase());
        markAsUpdated();
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>();
        if (tags != null) {
            tags.forEach(this::addTag);
        }
    }

    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    /**
     * Publish the article
     */
    public void publish() {
        validateForPublishing();
        this.status = ArticleStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
        markAsUpdated();
    }

    /**
     * Unpublish the article (move back to draft)
     */
    public void unpublish() {
        if (this.status != ArticleStatus.PUBLISHED) {
            throw new DomainException("Only published articles can be unpublished");
        }
        this.status = ArticleStatus.DRAFT;
        markAsUpdated();
    }

    /**
     * Archive the article
     */
    public void archive() {
        this.status = ArticleStatus.ARCHIVED;
        markAsUpdated();
    }

    /**
     * Increment view count
     */
    public void incrementViewCount() {
        this.viewCount++;
        // Note: Don't call markAsUpdated() to avoid updating timestamp for view count
    }

    /**
     * Check if article is published
     */
    public boolean isPublished() {
        return this.status == ArticleStatus.PUBLISHED;
    }

    /**
     * Check if article can be edited
     */
    public boolean canBeEdited() {
        return this.status == ArticleStatus.DRAFT || this.status == ArticleStatus.PUBLISHED;
    }

    // Validation methods

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new DomainException("Title cannot be empty");
        }
        if (title.length() < 10) {
            throw new DomainException("Title must be at least 10 characters");
        }
        if (title.length() > 200) {
            throw new DomainException("Title cannot exceed 200 characters");
        }
    }

    private void validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new DomainException("Content cannot be empty");
        }
        if (content.length() < 100) {
            throw new DomainException("Content must be at least 100 characters");
        }
    }

    private void validateForPublishing() {
        if (this.status == ArticleStatus.PUBLISHED) {
            throw new DomainException("Article is already published");
        }
        if (this.title == null || this.content == null) {
            throw new DomainException("Article must have title and content to be published");
        }
        if (this.categoryId == null) {
            throw new DomainException("Article must have a category to be published");
        }
        if (this.summary == null || this.summary.trim().isEmpty()) {
            throw new DomainException("Article must have a summary to be published");
        }
    }

    /**
     * Generate URL-friendly slug from title
     */
    private static String generateSlug(String title) {
        if (title == null) return null;

        return title.toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    @Override
    public String toString() {
        return "Article{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", slug='" + slug + '\'' +
                ", status=" + status +
                ", authorId=" + authorId +
                ", viewCount=" + viewCount +
                '}';
    }
}
