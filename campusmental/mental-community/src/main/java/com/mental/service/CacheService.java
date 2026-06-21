package com.mental.service;

/**
 * Redis 缓存服务 — Cache Aside 策略 + 延迟双删。
 */
public interface CacheService {

    /**
     * 第一删：立即删除帖子相关缓存（列表页 + 详情）
     */
    void evictPostCache(Long postId);

    /**
     * 延迟第二删：@Async 异步执行，800ms 后再次删除，防止并发读写入脏数据
     */
    void delayedDoubleDelete(Long postId);
}
