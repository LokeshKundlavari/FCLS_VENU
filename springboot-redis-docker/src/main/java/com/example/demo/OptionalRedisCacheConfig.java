package com.example.demo;

import org.springframework.cache.CacheManager;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.cache.RedisCacheManager;

@Configuration
public class OptionalRedisCacheConfig {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        try {
            // Test connectivity once
            factory.getConnection().ping();
            return RedisCacheManager.create(factory);
        } catch (Exception ex) {
            // Redis unreachable or DNS failure → fallback
            return new NoOpCacheManager();
        }
    }
}
