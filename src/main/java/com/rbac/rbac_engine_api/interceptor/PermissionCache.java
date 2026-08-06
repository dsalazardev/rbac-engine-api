package com.rbac.rbac_engine_api.interceptor;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PermissionCache {

    private static final long TTL_MILLIS = 5 * 60 * 1000;

    private record CacheEntry(Long rolId, long createdAt, Set<String> methodUrlKeys) {
        boolean isExpired() {
            return System.currentTimeMillis() - createdAt > TTL_MILLIS;
        }
    }

    private final ConcurrentHashMap<Long, CacheEntry> cache = new ConcurrentHashMap<>();

    /**
     * Devuelve las claves "METHOD:URL" del usuario, o null si no está cacheado o expiró.
     */
    public Set<String> get(Long userId) {
        CacheEntry entry = cache.get(userId);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            cache.remove(userId, entry);
            return null;
        }
        return entry.methodUrlKeys();
    }

    public void put(Long userId, Long rolId, Set<String> methodUrlKeys) {
        cache.put(userId, new CacheEntry(rolId, System.currentTimeMillis(), methodUrlKeys));
    }

    public void invalidateUser(Long userId) {
        cache.remove(userId);
    }

    public void invalidateRole(Long rolId) {
        cache.entrySet().removeIf(entry -> entry.getValue().rolId().equals(rolId));
    }
}
