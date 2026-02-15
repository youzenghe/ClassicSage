package com.classicsage.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 限流工具
 *
 * <p>基于 Redis 滑动窗口 + Lua 脚本实现。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedisTemplate<String, Object> redisTemplate;

    @Qualifier("rateLimitScript")
    private final DefaultRedisScript<Long> rateLimitScript;

    /**
     * 限流判断
     *
     * @param key      限流 key（业务唯一）
     * @param windowMs 窗口大小（毫秒）
     * @param limit    窗口内最大请求数
     * @return true=放行 false=拒绝
     */
    public boolean tryAcquire(String key, long windowMs, int limit) {
        try {
            Long result = redisTemplate.execute(
                    rateLimitScript,
                    Collections.singletonList(key),
                    String.valueOf(System.currentTimeMillis()),
                    String.valueOf(windowMs),
                    String.valueOf(limit));
            return result != null && result == 1L;
        } catch (Exception e) {
            log.warn("[限流] 异常，默认放行: {}", e.getMessage());
            return true;
        }
    }
}
