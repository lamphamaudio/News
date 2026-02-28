package com.example.news_service.domain.repository;

import java.util.List;

/**
 * Simple Page interface for pagination
 */
public interface Page<T> {
    List<T> getContent();

    int getPageNumber();

    int getPageSize();

    long getTotalElements();

    int getTotalPages();

    boolean hasNext();

    boolean hasPrevious();
}
