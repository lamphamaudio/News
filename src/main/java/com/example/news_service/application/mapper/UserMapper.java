package com.example.news_service.application.mapper;


import com.example.news_service.application.dto.Response.UserResponse;
import com.example.news_service.application.dto.Response.UserSummaryResponse;
import com.example.news_service.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for User
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "role", expression = "java(user.getRole().name())")
    @Mapping(target = "status", expression = "java(user.getStatus().name())")
    UserResponse toResponse(User user);

    UserSummaryResponse toSummaryResponse(User user);
}