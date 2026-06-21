package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.entity.Favorite;
import com.mental.entity.Post;
import com.mental.entity.User;
import com.mental.mapper.FavoriteMapper;
import com.mental.mapper.PostMapper;
import com.mental.mapper.UserMapper;
import com.mental.service.FavoriteService;
import com.mental.vo.FavoriteVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, PostMapper postMapper, UserMapper userMapper) {
        this.favoriteMapper = favoriteMapper;
        this.postMapper = postMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavorite(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        Favorite exist = favoriteMapper.selectOne(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getPostId, postId));
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
            return false;
        }
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setPostId(postId);
        favoriteMapper.insert(fav);
        return true;
    }

    @Override
    public boolean isFavorited(Long userId, Long postId) {
        if (userId == null || postId == null) {
            return false;
        }
        return favoriteMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getPostId, postId)) > 0;
    }

    @Override
    public List<FavoriteVO> getMyFavorites(Long userId) {
        List<Favorite> favs = favoriteMapper.selectList(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime));
        if (favs.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> postIds = favs.stream().map(Favorite::getPostId).collect(Collectors.toList());
        List<Post> posts = postMapper.selectBatchIds(postIds);
        Map<Long, Post> postMap = posts.stream().collect(Collectors.toMap(Post::getId, p -> p, (a, b) -> a));
        Map<Long, Favorite> favMap = favs.stream().collect(Collectors.toMap(Favorite::getPostId, f -> f, (a, b) -> a));

        List<Long> authorIds = posts.stream().map(Post::getUserId).distinct().collect(Collectors.toList());
        Map<Long, String> nickMap = userMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));

        return postIds.stream().map(pid -> {
            Post p = postMap.get(pid);
            if (p == null) return null;
            FavoriteVO vo = new FavoriteVO();
            vo.setPostId(p.getId());
            vo.setTitle(p.getTitle());
            vo.setContent(p.getContent());
            vo.setLikeCount(p.getLikeCount());
            vo.setCommentCount(p.getCommentCount());
            vo.setCreateTime(p.getCreateTime());
            vo.setFavoriteTime(favMap.get(pid).getCreateTime());
            if (Boolean.TRUE.equals(p.getIsAnonymous())) {
                vo.setAuthorName("匿名用户");
            } else {
                vo.setAuthorName(nickMap.getOrDefault(p.getUserId(), "用户"));
            }
            return vo;
        }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public long countFavorites(Long userId) {
        return favoriteMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId));
    }
}
