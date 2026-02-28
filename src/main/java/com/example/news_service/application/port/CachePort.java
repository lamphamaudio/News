package com.example.news_service.application.port;

public interface CachePort {

    /**
     * Store value in cache
     */
    void put(String key, Object value);

    /**
     * Get value from cache
     */
    <T> T get(String key, Class<T> type);

    /**
     * Remove value from cache
     */
    void evict(String key);

    /**
     * Clear all cache
     */
    void clear();

    /**
     * Check if key exists in cache
     */
    boolean exists(String key);
}