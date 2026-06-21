package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.context.UserContext;
import com.mental.dto.PostCreateDTO;
import com.mental.entity.Comment;
import com.mental.entity.Post;
import com.mental.entity.User;
import com.mental.common.BusinessException;
import com.mental.mapper.CommentMapper;
import com.mental.mapper.PostMapper;
import com.mental.mapper.UserMapper;
import com.mental.service.FavoriteService;
import com.mental.service.FollowService;
import com.mental.service.PostService;
import com.mental.vo.AuthorVO;
import com.mental.vo.CommentVO;
import com.mental.vo.PostDetailVO;
import com.mental.vo.PostVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Service
public class PostServiceImpl implements PostService {

    private static final Logger log = LoggerFactory.getLogger(PostServiceImpl.class);
    private static final String ANONYMOUS_DISPLAY = "匿名用户";

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final FollowService followService;
    private final FavoriteService favoriteService;
    private final CacheServiceImpl cacheServiceImpl;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public PostServiceImpl(PostMapper postMapper, UserMapper userMapper, CommentMapper commentMapper,
                           FollowService followService, FavoriteService favoriteService,
                           CacheServiceImpl cacheServiceImpl) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.commentMapper = commentMapper;
        this.followService = followService;
        this.favoriteService = favoriteService;
        this.cacheServiceImpl = cacheServiceImpl;
    }

    @Override
    public Post createPost(PostCreateDTO dto, Long userId) {
        Long uid = UserContext.requireUserId();
        if (userId != null && !uid.equals(userId)) {
            throw new BusinessException("用户身份不一致");
        }
        Post post = new Post();
        post.setUserId(uid);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setIsAnonymous(Boolean.TRUE.equals(dto.getIsAnonymous()));
        post.setLikeCount(0);
        post.setCommentCount(0);
        postMapper.insert(post);

        // 清除列表缓存，让下次请求走 DB 获取最新数据
        cacheServiceImpl.postListCachePatternEvict();

        return post;
    }

    @Override
    public Page<PostVO> listPosts(int page, int size) {
        // === Cache Aside 读路径 ===
        String cacheKey = CacheServiceImpl.postListCacheKey(page, size);
        String cached = cacheServiceImpl.getPostListCache(cacheKey);
        if (cached != null) {
            try {
                Page<PostVO> cachedPage = objectMapper.readValue(cached, new TypeReference<Page<PostVO>>() {});
                if (cachedPage != null) {
                    return cachedPage;
                }
            } catch (Exception e) {
                log.warn("反序列化帖子列表缓存失败，回源 DB", e);
            }
        }

        // 缓存未命中 → 查 DB
        Page<Post> mpPage = new Page<>(page, size);
        postMapper.selectPage(mpPage, Wrappers.<Post>lambdaQuery().orderByDesc(Post::getCreateTime));

        Map<Long, String> nicknameMap = buildNicknameMap(mpPage.getRecords());

        Page<PostVO> voPage = new Page<>(mpPage.getCurrent(), mpPage.getSize(), mpPage.getTotal());
        voPage.setRecords(mpPage.getRecords().stream().map(p -> toPostVO(p, nicknameMap)).collect(Collectors.toList()));

        // 写 Redis
        try {
            String json = objectMapper.writeValueAsString(voPage);
            cacheServiceImpl.setPostListCache(cacheKey, json, CacheServiceImpl.POST_LIST_TTL_SECONDS);
        } catch (Exception e) {
            log.warn("序列化帖子列表缓存失败", e);
        }

        return voPage;
    }

    @Override
    public Page<PostVO> listMyPosts(Long userId, int page, int size) {
        // 个人帖子列表不缓存（实时性要求高 + 访问频次低）
        Page<Post> mpPage = new Page<>(page, size);
        postMapper.selectPage(mpPage, Wrappers.<Post>lambdaQuery()
                .eq(Post::getUserId, userId)
                .orderByDesc(Post::getCreateTime));

        Map<Long, String> nicknameMap = buildNicknameMap(mpPage.getRecords());
        Page<PostVO> voPage = new Page<>(mpPage.getCurrent(), mpPage.getSize(), mpPage.getTotal());
        voPage.setRecords(mpPage.getRecords().stream().map(p -> toPostVO(p, nicknameMap)).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public PostDetailVO getDetail(Long postId) {
        // === Cache Aside 读路径 ===
        String cached = cacheServiceImpl.getPostDetailCache(postId);
        if (cached != null) {
            try {
                PostDetailVO vo = objectMapper.readValue(cached, PostDetailVO.class);
                if (vo != null) {
                    // 关注/收藏状态实时性要求高，覆盖为最新值
                    overrideRealtimeStatus(vo);
                    return vo;
                }
            } catch (Exception e) {
                log.warn("反序列化帖子详情缓存失败，回源 DB", e);
            }
        }

        // 缓存未命中 → 查 DB
        PostDetailVO vo = buildDetailFromDb(postId);

        // 写 Redis
        try {
            String json = objectMapper.writeValueAsString(vo);
            cacheServiceImpl.setPostDetailCache(postId, json);
        } catch (Exception e) {
            log.warn("序列化帖子详情缓存失败", e);
        }

        return vo;
    }

    private PostDetailVO buildDetailFromDb(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        User authorUser = userMapper.selectById(post.getUserId());
        PostDetailVO vo = new PostDetailVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setIsAnonymous(post.getIsAnonymous());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setCreateTime(post.getCreateTime());

        AuthorVO author = new AuthorVO();
        author.setUserId(post.getUserId());
        if (Boolean.TRUE.equals(post.getIsAnonymous())) {
            author.setNickname(ANONYMOUS_DISPLAY);
            author.setAvatar(null);
        } else if (authorUser != null) {
            author.setNickname(authorUser.getNickname());
            author.setAvatar(authorUser.getAvatar());
        } else {
            author.setNickname("用户已注销");
            author.setAvatar(null);
        }
        vo.setAuthor(author);

        // 关注/收藏状态
        Long currentUserId = tryGetCurrentUserId();
        if (currentUserId != null) {
            vo.setIsFollowed(followService.isFollowing(currentUserId, post.getUserId()));
            vo.setIsFavorited(favoriteService.isFavorited(currentUserId, postId));
        } else {
            vo.setIsFollowed(false);
            vo.setIsFavorited(false);
        }
        vo.setAuthorFollowingCount(followService.countFollowing(post.getUserId()));
        vo.setAuthorFollowerCount(followService.countFollowers(post.getUserId()));

        List<Comment> comments = commentMapper.selectList(
                Wrappers.<Comment>lambdaQuery().eq(Comment::getPostId, postId).orderByAsc(Comment::getCreateTime));
        if (comments.isEmpty()) {
            vo.setComments(Collections.emptyList());
            return vo;
        }

        Map<Long, String> commentNickMap = buildNicknameMapFromUserIds(
                comments.stream().map(Comment::getUserId).distinct().collect(Collectors.toList()));

        vo.setComments(comments.stream().map(c -> {
            CommentVO cv = new CommentVO();
            cv.setId(c.getId());
            cv.setContent(c.getContent());
            cv.setCreateTime(c.getCreateTime());
            cv.setUserName(commentNickMap.getOrDefault(c.getUserId(), "用户"));
            cv.setIsAnonymous(false);
            return cv;
        }).collect(Collectors.toList()));

        return vo;
    }

    /** 覆盖缓存中的实时状态字段（关注/收藏） */
    private void overrideRealtimeStatus(PostDetailVO vo) {
        Long currentUserId = tryGetCurrentUserId();
        if (currentUserId != null && vo.getAuthor() != null && vo.getAuthor().getUserId() != null) {
            vo.setIsFollowed(followService.isFollowing(currentUserId, vo.getAuthor().getUserId()));
            vo.setIsFavorited(favoriteService.isFavorited(currentUserId, vo.getId()));
        }
    }

    /** 尝试获取当前用户ID（没有登录信息时返回 null） */
    private Long tryGetCurrentUserId() {
        try {
            return UserContext.requireUserId();
        } catch (Exception e) {
            return null;
        }
    }

    private Map<Long, String> buildNicknameMap(List<Post> posts) {
        List<Long> ids = posts.stream().map(Post::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        return buildNicknameMapFromUserIds(ids);
    }

    private Map<Long, String> buildNicknameMapFromUserIds(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> users = userMapper.selectList(Wrappers.<User>lambdaQuery().in(User::getId, userIds));
        return users.stream().collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));
    }

    private PostVO toPostVO(Post p, Map<Long, String> nicknameMap) {
        PostVO vo = new PostVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setContent(p.getContent());
        vo.setIsAnonymous(p.getIsAnonymous());
        vo.setLikeCount(p.getLikeCount());
        vo.setCommentCount(p.getCommentCount());
        vo.setCreateTime(p.getCreateTime());
        if (Boolean.TRUE.equals(p.getIsAnonymous())) {
            vo.setAuthorName(ANONYMOUS_DISPLAY);
        } else {
            vo.setAuthorName(nicknameMap.getOrDefault(p.getUserId(), "用户"));
        }
        return vo;
    }
}
