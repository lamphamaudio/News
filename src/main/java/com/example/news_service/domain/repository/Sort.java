package com.example.news_service.domain.repository;

/**
 * Sort interface for sorting parameters
 */
public interface Sort {
    static Sort by(String... properties) {
        return new SortImpl(properties);
    }

    static Sort unsorted() {
        return new SortImpl();
    }
}
