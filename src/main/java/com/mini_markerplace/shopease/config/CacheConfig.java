package com.mini_markerplace.shopease.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Activates Spring's annotation-driven cache management.
 * Kept as a separate @Configuration so @WebMvcTest slice tests
 * do not load it (they only load web-tier beans).
 * Spring Boot 4.x removed CacheAutoConfiguration, so a CacheManager
 * bean is declared explicitly here.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("categories", "featuredProducts");
    }
}
