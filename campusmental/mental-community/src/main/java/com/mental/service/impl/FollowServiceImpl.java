package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.entity.Follow;
import com.mental.entity.User;
import com.mental.mapper.FollowMapper;
import com.mental.mapper.UserMapper;
import com.mental.service.FollowService;
import com.mental.vo.FollowVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FollowServiceImpl implements FollowService {

    private final FollowMapper followMapper;
    private final UserMapper userMapper;

    public FollowServiceImpl(FollowMapper followMapper, UserMapper userMapper) {
        this.followMapper = followMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFollow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new BusinessException("不能关注自己");
        }
        User target = userMapper.selectById(followingId);
        if (target == null) {
            throw new BusinessException("用户不存在");
        }
        Follow exist = followMapper.selectOne(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId));
        if (exist != null) {
            followMapper.deleteById(exist.getId());
            return false;
        }
        Follow follow = new Follow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        followMapper.insert(follow);
        return true;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        if (followerId == null || followingId == null) {
            return false;
        }
        return followMapper.selectCount(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId)) > 0;
    }

    @Override
    public List<FollowVO> getFollowing(Long userId) {
        List<Follow> follows = followMapper.selectList(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowerId, userId)
                .orderByDesc(Follow::getCreateTime));
        if (follows.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = follows.stream().map(Follow::getFollowingId).collect(Collectors.toList());
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        return follows.stream().map(f -> {
            FollowVO vo = new FollowVO();
            vo.setUserId(f.getFollowingId());
            vo.setFollowTime(f.getCreateTime());
            User u = userMap.get(f.getFollowingId());
            if (u != null) {
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<FollowVO> getFollowers(Long userId) {
        List<Follow> follows = followMapper.selectList(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowingId, userId)
                .orderByDesc(Follow::getCreateTime));
        if (follows.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = follows.stream().map(Follow::getFollowerId).collect(Collectors.toList());
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        return follows.stream().map(f -> {
            FollowVO vo = new FollowVO();
            vo.setUserId(f.getFollowerId());
            vo.setFollowTime(f.getCreateTime());
            User u = userMap.get(f.getFollowerId());
            if (u != null) {
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public long countFollowing(Long userId) {
        return followMapper.selectCount(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowerId, userId));
    }

    @Override
    public long countFollowers(Long userId) {
        return followMapper.selectCount(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getFollowingId, userId));
    }
}
