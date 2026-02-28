package com.example.news_service.application.mapper;

import com.example.news_service.application.dto.Response.ArticleResponse;
import com.example.news_service.application.dto.Response.ArticleSummaryResponse;
import com.example.news_service.domain.model.Article;
import org.mapstruct.*;

/**
 * MapStruct mapper for Article
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ArticleMapper {

    @Mapping(target = "status", expression = "java(article.getStatus().name())")
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "category", ignore = true)
    ArticleResponse toResponse(Article article);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "category", ignore = true)
    ArticleSummaryResponse toSummaryResponse(Article article);

    @AfterMapping
    default void setRelations(@MappingTarget ArticleResponse response, Article article) {
        // Relations will be set by service layer
    }
}