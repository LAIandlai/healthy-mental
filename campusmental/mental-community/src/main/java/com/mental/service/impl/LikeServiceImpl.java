package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.dto.PostCountUpdateDTO;
import com.mental.entity.LikeRecord;
import com.mental.entity.Post;
import com.mental.common.BusinessException;
import com.mental.mapper.LikeRecordMapper;
import com.mental.mapper.PostMapper;
import com.mental.mq.MessageSender;
import com.mental.service.CacheService;
import com.mental.service.LikeService;
import com.mental.websocket.MentalWebSocketHandler;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
public class LikeServiceImpl implements LikeService {

    private static final String KEY_PREFIX = "mental:like:post:";

    private final LikeRecordMapper likeRecordMapper;
    private final PostMapper postMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final MentalWebSocketHandler mentalWebSocketHandler;
    private final MessageSender messageSender;
    private final CacheService cacheService;

    public LikeServiceImpl(LikeRecordMapper likeRecordMapper,
                           PostMapper postMapper,
                           StringRedisTemplate stringRedisTemplate,
                           MentalWebSocketHandler mentalWebSocketHandler,
                           MessageSender messageSender,
                           CacheService cacheService) {
        this.likeRecordMapper = likeRecordMapper;
        this.postMapper = postMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.mentalWebSocketHandler = mentalWebSocketHandler;
        this.messageSender = messageSender;
        this.cacheService = cacheService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(Long postId, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        String key = likeKey(postId, userId);
        if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
            doLike(postId, userId, key, post);
        } else {
            doUnlike(postId, userId, key);
        }
    }

    private void doLike(Long postId, Long userId, String key, Post post) {
        LikeRecord record = new LikeRecord();
        record.setPostId(postId);
        record.setUserId(userId);
        try {
            likeRecordMapper.insert(record);
        } catch (DataIntegrityViolationException e) {
            stringRedisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);
            return;
        }
        stringRedisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);

        // Cache Aside: 第一删 — 立即清除帖子缓存
        cacheService.evictPostCache(postId);

        // 异步 MQ: 计数更新 DB + 延迟第二删
        PostCountUpdateDTO msg = new PostCountUpdateDTO();
        msg.setPostId(postId);
        msg.setType("like");
        msg.setDelta(1);
        messageSender.sendPostCountUpdate(msg);

        notifyPostAuthorNewLike(post, userId);
    }

    private void notifyPostAuthorNewLike(Post post, Long likerUserId) {
        Long authorId = post.getUserId();
        if (authorId != null && !authorId.equals(likerUserId)) {
            mentalWebSocketHandler.sendMessageToUser(authorId, "你的帖子收到了新赞");
        }
    }

    private void doUnlike(Long postId, Long userId, String key) {
        int removed = likeRecordMapper.delete(
                Wrappers.<LikeRecord>lambdaQuery()
                        .eq(LikeRecord::getPostId, postId)
                        .eq(LikeRecord::getUserId, userId));
        stringRedisTemplate.delete(key);

        if (removed > 0) {
            // Cache Aside: 第一删
            cacheService.evictPostCache(postId);

            // 异步 MQ: 计数更新 DB + 延迟第二删
            PostCountUpdateDTO msg = new PostCountUpdateDTO();
            msg.setPostId(postId);
            msg.setType("like");
            msg.setDelta(-1);
            messageSender.sendPostCountUpdate(msg);
        }
    }

    @Override
    public boolean getLikeStatus(Long postId, Long userId) {
        String key = likeKey(postId, userId);
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
            return true;
        }
        Long cnt = likeRecordMapper.selectCount(
                Wrappers.<LikeRecord>lambdaQuery()
                        .eq(LikeRecord::getPostId, postId)
                        .eq(LikeRecord::getUserId, userId));
        return cnt != null && cnt > 0;
    }

    private static String likeKey(Long postId, Long userId) {
        return KEY_PREFIX + postId + ":" + userId;
    }
}
