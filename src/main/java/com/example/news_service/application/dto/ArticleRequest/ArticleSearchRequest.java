package com.example.news_service.application.dto.ArticleRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSearchRequest {

    private String keyword;
    private Long categoryId;
    private Long authorId;
    private String tag;
    private String status;

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 20;

    @Builder.Default
    private String sortBy = "publishedAt";

    @Builder.Default
    private String sortDirection = "DESC";
}