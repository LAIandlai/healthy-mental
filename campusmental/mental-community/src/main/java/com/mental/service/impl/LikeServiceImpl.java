package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.entity.LikeRecord;
import com.mental.entity.Post;
import com.mental.common.BusinessException;
import com.mental.mapper.LikeRecordMapper;
import com.mental.mapper.PostMapper;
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

    public LikeServiceImpl(LikeRecordMapper likeRecordMapper,
                           PostMapper postMapper,
                           StringRedisTemplate stringRedisTemplate,
                           MentalWebSocketHandler mentalWebSocketHandler) {
        this.likeRecordMapper = likeRecordMapper;
        this.postMapper = postMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.mentalWebSocketHandler = mentalWebSocketHandler;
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
        postMapper.update(null,
                Wrappers.<Post>lambdaUpdate()
                        .eq(Post::getId, postId)
                        .setSql("like_count = like_count + 1"));
        stringRedisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);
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
        if (removed > 0) {
            postMapper.update(null,
                    Wrappers.<Post>lambdaUpdate()
                            .eq(Post::getId, postId)
                            .gt(Post::getLikeCount, 0)
                            .setSql("like_count = like_count - 1"));
        }
        stringRedisTemplate.delete(key);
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
