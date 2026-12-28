package com.artsybysam.api.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

/**
 * Bounded, per-instance caches for metadata fetched from Google Apps Script.
 * Each cache has an independent expiry policy so newly added gallery content
 * becomes visible after a short, predictable refresh window.
 */
@Configuration
public class GalleryCacheConfiguration {

    @Bean
    public CacheManager cacheManager(
            @Value("${artsy.gallery.cache.ttl.folders-seconds:300}") long foldersTtlSeconds,
            @Value("${artsy.gallery.cache.ttl.images-seconds:120}") long imagesTtlSeconds,
            @Value("${artsy.gallery.cache.ttl.settings-seconds:600}") long settingsTtlSeconds,
            @Value("${artsy.gallery.cache.maximum-size:500}") long maximumSize) {

        if (foldersTtlSeconds <= 0 || imagesTtlSeconds <= 0
                || settingsTtlSeconds <= 0 || maximumSize <= 0) {
            throw new IllegalArgumentException(
                    "Gallery cache TTLs and maximum size must all be greater than zero.");
        }

        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(List.of(
                buildCache("galleryFolders", foldersTtlSeconds, maximumSize),
                buildCache("galleryImages", imagesTtlSeconds, maximumSize),
                buildCache("gallerySettings", settingsTtlSeconds, maximumSize)
        ));
        return cacheManager;
    }

    private CaffeineCache buildCache(String name, long ttlSeconds, long maximumSize) {
        return new CaffeineCache(name, Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofSeconds(ttlSeconds))
                .maximumSize(maximumSize)
                .recordStats()
                .build());
    }
}
