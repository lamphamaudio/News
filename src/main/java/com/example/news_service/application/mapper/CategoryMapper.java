package com.example.news_service.application.mapper;

import com.example.news_service.application.dto.Response.CategoryResponse;
import com.example.news_service.domain.model.Category;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Category
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "articleCount", source = "articleCount")
    CategoryResponse toResponse(Category category, Long articleCount);
}