package com.example.news_service.domain.exception;

public class DuplicateEntityException extends DomainException {

    public DuplicateEntityException(String entityName, String field, String value) {
        super(
                String.format("%s with %s '%s' already exists", entityName, field, value),
                "DUPLICATE_ENTITY"
        );
    }
}