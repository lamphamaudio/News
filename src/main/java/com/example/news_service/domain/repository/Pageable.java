package com.example.news_service.domain.repository;

/**
 * Pageable interface for pagination parameters
 */
public interface Pageable {
    int getPageNumber();

    int getPageSize();

    Sort getSort();

    static Pageable of(int page, int size) {
        return new PageRequest(page, size, Sort.unsorted());
    }

    static Pageable of(int page, int size, Sort sort) {
        return new PageRequest(page, size, sort);
    }
}
