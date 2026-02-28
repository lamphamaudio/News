package com.example.news_service.infrastructure.persistence.jpa.repository;

import com.example.news_service.domain.model.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.news_service.infrastructure.persistence.jpa.entity.ArticleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaArticleRepository extends JpaRepository<ArticleEntity, Long> {

        Optional<ArticleEntity> findBySlug(String slug);

        Page<ArticleEntity> findByStatus(ArticleStatus status, Pageable pageable);

        Page<ArticleEntity> findByCategoryId(Long categoryId, Pageable pageable);

        Page<ArticleEntity> findByAuthorId(Long authorId, Pageable pageable);

        @Query("SELECT a FROM ArticleEntity a WHERE :tag MEMBER OF a.tags")
        Page<ArticleEntity> findByTag(@Param("tag") String tag, Pageable pageable);

        @Query("SELECT a FROM ArticleEntity a WHERE " +
                        "LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(a.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
        Page<ArticleEntity> search(@Param("keyword") String keyword, Pageable pageable);

        @Query("SELECT a FROM ArticleEntity a WHERE a.status = 'PUBLISHED' " +
                        "ORDER BY a.publishedAt DESC")
        Page<ArticleEntity> findPublishedArticles(Pageable pageable);

        @Query("SELECT a FROM ArticleEntity a WHERE a.status = 'PUBLISHED' " +
                        "AND a.publishedAt >= :since ORDER BY a.viewCount DESC")
        List<ArticleEntity> findTrendingArticles(@Param("since") LocalDateTime since, Pageable pageable);

        boolean existsBySlug(String slug);

        long countByAuthorId(Long authorId);

        long countByCategoryId(Long categoryId);
}