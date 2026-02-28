package com.example.news_service.application.dto.Response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Article summary response (for lists)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSummaryResponse {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String thumbnailUrl;
    private Long viewCount;
    private LocalDateTime publishedAt;
    private UserSummaryResponse author;
    private CategoryResponse category;
}