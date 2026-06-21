package com.mental.service.impl;

import com.mental.config.AsyncConfig;
import com.mental.service.CacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Cache Aside 策略 + 延迟双删实现。
 *
 * 读流程：查 Redis → 命中返回 / 未命中查 DB → 写 Redis（TTL 30 min）
 * 写流程：先删缓存 → 更新 DB（异步 MQ）→ 延迟 N ms 再删一次（防止并发读写入脏数据）
 */
@Service
public class CacheServiceImpl implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheServiceImpl.class);

    /** 帖子列表缓存前缀（每页一个 key） */
    private static final String POST_LIST_PREFIX = "mental:cache:post:list:";
    /** 帖子详情缓存前缀 */
    private static final String POST_DETAIL_PREFIX = "mental:cache:post:detail:";
    /** 帖子列表缓存过期时间 */
    public static final long POST_LIST_TTL_SECONDS = 600;   // 10 min
    /** 帖子详情缓存过期时间 */
    public static final long POST_DETAIL_TTL_SECONDS = 1800; // 30 min
    /** 延迟双删等待毫秒数 */
    private static final long DOUBLE_DELETE_DELAY_MS = 800;

    private final StringRedisTemplate stringRedisTemplate;

    public CacheServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    // ==================== 读缓存 ====================

    public String getPostListCache(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public void setPostListCache(String key, String json, long ttlSeconds) {
        stringRedisTemplate.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
    }

    public String getPostDetailCache(Long postId) {
        return stringRedisTemplate.opsForValue().get(POST_DETAIL_PREFIX + postId);
    }

    public void setPostDetailCache(Long postId, String json) {
        stringRedisTemplate.opsForValue().set(POST_DETAIL_PREFIX + postId, json,
                POST_DETAIL_TTL_SECONDS, TimeUnit.SECONDS);
    }

    // ==================== 写缓存（删除） ====================

    @Override
    public void evictPostCache(Long postId) {
        // 删除详情缓存
        stringRedisTemplate.delete(POST_DETAIL_PREFIX + postId);
        // 批量删除列表缓存（模糊匹配）
        evictPostListPattern();
        log.debug("第一删：已清除帖子 {} 的 Redis 缓存", postId);
    }

    @Override
    @Async(AsyncConfig.ASYNC_EXECUTOR_NAME)
    public void delayedDoubleDelete(Long postId) {
        try {
            Thread.sleep(DOUBLE_DELETE_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        stringRedisTemplate.delete(POST_DETAIL_PREFIX + postId);
        evictPostListPattern();
        log.debug("延迟第二删：已再次清除帖子 {} 的 Redis 缓存", postId);
    }

    /**
     * 公开的列表缓存清除方法（供 PostServiceImpl.createPost 等调用）
     */
    public void postListCachePatternEvict() {
        evictPostListPattern();
    }

    /**
     * 清除所有帖子列表缓存（key 匹配 mental:cache:post:list:*）
     */
    private void evictPostListPattern() {
        Set<String> keys = stringRedisTemplate.keys(POST_LIST_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }

    // ==================== 工具方法 ====================

    public static String postListCacheKey(int page, int size) {
        return POST_LIST_PREFIX + page + ":" + size;
    }

    public static String postDetailCacheKey(Long postId) {
        return POST_DETAIL_PREFIX + postId;
    }
}
