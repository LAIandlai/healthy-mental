package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.dto.CommentCreateDTO;
import com.mental.dto.PostCountUpdateDTO;
import com.mental.entity.Comment;
import com.mental.entity.Post;
import com.mental.entity.User;
import com.mental.common.BusinessException;
import com.mental.mapper.CommentMapper;
import com.mental.mapper.PostMapper;
import com.mental.mapper.UserMapper;
import com.mental.mq.MessageSender;
import com.mental.service.CacheService;
import com.mental.service.CommentService;
import com.mental.vo.CommentVO;
import com.mental.websocket.MentalWebSocketHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final MentalWebSocketHandler mentalWebSocketHandler;
    private final MessageSender messageSender;
    private final CacheService cacheService;

    public CommentServiceImpl(CommentMapper commentMapper, PostMapper postMapper, UserMapper userMapper,
                              MentalWebSocketHandler mentalWebSocketHandler,
                              MessageSender messageSender,
                              CacheService cacheService) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.mentalWebSocketHandler = mentalWebSocketHandler;
        this.messageSender = messageSender;
        this.cacheService = cacheService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment addComment(CommentCreateDTO dto, Long userId) {
        Post post = postMapper.selectById(dto.getPostId());
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        commentMapper.insert(comment);

        // Cache Aside: 第一删 — 立即清除帖子缓存
        cacheService.evictPostCache(dto.getPostId());

        // 异步 MQ: 计数更新 DB + 延迟第二删
        PostCountUpdateDTO msg = new PostCountUpdateDTO();
        msg.setPostId(dto.getPostId());
        msg.setType("comment");
        msg.setDelta(1);
        messageSender.sendPostCountUpdate(msg);

        Long authorId = post.getUserId();
        if (authorId != null && !authorId.equals(userId)) {
            mentalWebSocketHandler.sendMessageToUser(authorId, "你的帖子有新评论");
        }

        return comment;
    }

    @Override
    public Page<CommentVO> listCommentsByPost(Long postId, int page, int size) {
        Page<Comment> mpPage = new Page<>(page, size);
        commentMapper.selectPage(mpPage,
                Wrappers.<Comment>lambdaQuery()
                        .eq(Comment::getPostId, postId)
                        .orderByAsc(Comment::getCreateTime));

        List<Comment> records = mpPage.getRecords();
        if (records.isEmpty()) {
            Page<CommentVO> empty = new Page<>(mpPage.getCurrent(), mpPage.getSize(), mpPage.getTotal());
            empty.setRecords(Collections.emptyList());
            return empty;
        }

        List<Long> userIds = records.stream().map(Comment::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> nicknameMap = buildNicknameMap(userIds);

        Page<CommentVO> voPage = new Page<>(mpPage.getCurrent(), mpPage.getSize(), mpPage.getTotal());
        voPage.setRecords(records.stream().map(c -> toVO(c, nicknameMap)).collect(Collectors.toList()));
        return voPage;
    }

    private Map<Long, String> buildNicknameMap(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> users = userMapper.selectList(Wrappers.<User>lambdaQuery().in(User::getId, userIds));
        return users.stream().collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));
    }

    private static CommentVO toVO(Comment c, Map<Long, String> nicknameMap) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setContent(c.getContent());
        vo.setCreateTime(c.getCreateTime());
        vo.setUserName(nicknameMap.getOrDefault(c.getUserId(), "用户"));
        vo.setIsAnonymous(false);
        return vo;
    }
}
