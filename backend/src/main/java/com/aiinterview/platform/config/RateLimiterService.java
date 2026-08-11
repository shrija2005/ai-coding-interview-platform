package com.aiinterview.platform.config;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Simple fixed-window rate limiter backed by Redis INCR + EXPIRE. Good enough to
 * protect the code-execution endpoints from abuse without needing a token-bucket
 * library; a sliding window can replace this later if burst behavior matters.
 */
@Service
public class RateLimiterService {

    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * @return true if the caller is within the limit and the action is allowed.
     */
    public boolean tryAcquire(String key, int maxPerWindow, Duration window) {
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == null) {
            return true; // fail open if Redis is unreachable -- don't block the whole feature on cache availability
        }
        if (count == 1L) {
            redisTemplate.expire(key, window);
        }
        return count <= maxPerWindow;
    }
}
