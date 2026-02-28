package com.example.news_service.application.dto.ArticleRequest;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateArticleRequest {

    @Size(min = 10, max = 200, message = "Title must be between 10 and 200 characters")
    private String title;

    @Size(min = 100, message = "Content must be at least 100 characters")
    private String content;

    @Size(max = 500, message = "Summary cannot exceed 500 characters")
    private String summary;

    private Long categoryId;

    private String thumbnailUrl;

    private List<String> tags;
}