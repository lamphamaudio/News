package com.example.news_service.domain.repository;

/**
 * Simple Sort implementation
 */
public class SortImpl implements Sort {
    private final String[] properties;

    public SortImpl(String... properties) {
        this.properties = properties;
    }

    public String[] getProperties() {
        return properties;
    }
}
