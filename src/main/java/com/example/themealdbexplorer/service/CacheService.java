package com.example.themealdbexplorer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CacheService {

    private final long ttlMillis;
    private final int maxSize;

    // LRU Cache (Least Recently Used eviction)
    private final Map<String, CacheEntry> cache =
            new LinkedHashMap<>(16, 0.75f, true);

    public CacheService(
            @Value("${cache.ttl-seconds:300}") long ttlSeconds,
            @Value("${cache.max-size:200}") int maxSize) {
        this.ttlMillis = ttlSeconds * 1000L;
        this.maxSize = maxSize;
    }

    private static class CacheEntry {
        private final Object value;
        private final long expiresAt;

        private CacheEntry(Object value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized <T> T get(String key, Class<T> type) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }

        long now = Instant.now().toEpochMilli();
        if (entry.expiresAt < now) {
            cache.remove(key);
            return null;
        }
        return (T) entry.value;
    }

    public synchronized void put(String key, Object value) {
        long expiresAt = Instant.now().toEpochMilli() + ttlMillis;
        cache.put(key, new CacheEntry(value, expiresAt));
        enforceMaxSize();
    }

    private void enforceMaxSize() {
        if (cache.size() <= maxSize) {
            return;
        }
        Iterator<String> it = cache.keySet().iterator();
        while (cache.size() > maxSize && it.hasNext()) {
            it.next();
            it.remove();
        }
    }
}
