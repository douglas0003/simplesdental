package com.simplesdental.product.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RedisConfigTest {

    @Mock
    private RedisConnectionFactory connectionFactory;

    @Test
    void testCacheManagerBean() {
        // Given
        RedisConfig redisConfig = new RedisConfig();

        // When
        CacheManager cacheManager = redisConfig.cacheManager(connectionFactory);

        // Then
        assertNotNull(cacheManager);
        assertTrue(cacheManager instanceof RedisCacheManager);
    }

    @Test
    void testCacheManagerConfiguration() {
        // Given
        RedisConfig redisConfig = new RedisConfig();

        // When
        CacheManager cacheManager = redisConfig.cacheManager(connectionFactory);

        // Then
        assertNotNull(cacheManager);
        // Redis cache manager doesn't pre-create cache names, they are created on demand
        assertTrue(cacheManager instanceof RedisCacheManager);
    }
}
