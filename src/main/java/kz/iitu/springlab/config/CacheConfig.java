package kz.iitu.springlab.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Lab 13, task 1. Caching is switched on in its own configuration class, not on the application class,
 * so a test slice or a profile can leave it out. The store is Caffeine (variant 1); its size and expiry
 * come from spring.cache.caffeine.spec in application.yml.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
