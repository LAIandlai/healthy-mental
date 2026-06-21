package com.mental.service;

import com.mental.vo.FollowVO;

import java.util.List;

public interface FollowService {

    /** 切换关注/取消关注，返回当前是否关注 */
    boolean toggleFollow(Long followerId, Long followingId);

    /** 查询是否已关注 */
    boolean isFollowing(Long followerId, Long followingId);

    /** 我关注的人 */
    List<FollowVO> getFollowing(Long userId);

    /** 关注我的人 */
    List<FollowVO> getFollowers(Long userId);

    /** 关注数 */
    long countFollowing(Long userId);

    /** 粉丝数 */
    long countFollowers(Long userId);
}
