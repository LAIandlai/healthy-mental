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
import com.mental.service.PostService;
import com.mental.vo.AuthorVO;
import com.mental.vo.CommentVO;
import com.mental.vo.PostDetailVO;
import com.mental.vo.PostVO;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private static final String ANONYMOUS_DISPLAY = "匿名用户";

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;

    public PostServiceImpl(PostMapper postMapper, UserMapper userMapper, CommentMapper commentMapper) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.commentMapper = commentMapper;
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
        return post;
    }

    @Override
    public Page<PostVO> listPosts(int page, int size) {
        Page<Post> mpPage = new Page<>(page, size);
        postMapper.selectPage(mpPage, Wrappers.<Post>lambdaQuery().orderByDesc(Post::getCreateTime));

        Map<Long, String> nicknameMap = buildNicknameMap(mpPage.getRecords());

        Page<PostVO> voPage = new Page<>(mpPage.getCurrent(), mpPage.getSize(), mpPage.getTotal());
        voPage.setRecords(mpPage.getRecords().stream().map(p -> toPostVO(p, nicknameMap)).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public PostDetailVO getDetail(Long postId) {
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
