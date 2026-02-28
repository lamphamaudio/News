package com.example.news_service.domain.repository;

/**
 * Simple Pageable implementation
 */
public class PageRequest implements Pageable {
    private final int page;
    private final int size;
    private final Sort sort;

    public PageRequest(int page, int size, Sort sort) {
        this.page = page;
        this.size = size;
        this.sort = sort;
    }

    @Override
    public int getPageNumber() {
        return page;
    }

    @Override
    public int getPageSize() {
        return size;
    }

    @Override
    public Sort getSort() {
        return sort;
    }
}
