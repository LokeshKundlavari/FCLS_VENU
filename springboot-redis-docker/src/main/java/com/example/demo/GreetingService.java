package com.example.demo;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    /**
     * First call -> executes method
     * Subsequent calls served from Redis cache
     */
    @Cacheable(value = "greetings", key = "#name")
    public String getGreeting(String name) {
        simulateSlowService();
        return "Hello " + name;
    }

    /**
     * UPDATE / CREATE
     * Always executes and updates Redis cache
     */
    @CachePut(value = "greetings", key = "#name")
    public String updateGreeting(String name) {
        simulateSlowService();
        return "Hello " + name + " (updated)";
    }

    /**
     * DELETE single cache entry
     */
    @CacheEvict(value = "greetings", key = "#name")
    public void evictGreeting(String name) {
        // No implementation needed
        // Cache eviction happens automatically
    }

    /**
     * DELETE all cache entries
     */
    @CacheEvict(value = "greetings", allEntries = true)
    public void evictAllGreetings() {
        // Clears entire cache
    }

    private void simulateSlowService() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {
        }
    }
}
