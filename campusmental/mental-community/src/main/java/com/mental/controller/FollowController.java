package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.service.FollowService;
import com.mental.vo.FollowVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follow")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    /** 关注/取消关注用户，返回当前关注状态 */
    @PostMapping("/user/{userId}")
    public Result<Map<String, Object>> toggle(@PathVariable Long userId) {
        Long myId = UserContext.requireUserId();
        boolean followed = followService.toggleFollow(myId, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("followed", followed);
        result.put("followerCount", followService.countFollowers(userId));
        return Result.success(result);
    }

    /** 查询是否已关注某用户 */
    @GetMapping("/user/{userId}/status")
    public Result<Boolean> status(@PathVariable Long userId) {
        Long myId = UserContext.requireUserId();
        return Result.success(followService.isFollowing(myId, userId));
    }

    /** 我关注的人 */
    @GetMapping("/my/following")
    public Result<List<FollowVO>> myFollowing() {
        Long myId = UserContext.requireUserId();
        return Result.success(followService.getFollowing(myId));
    }

    /** 关注我的人（粉丝） */
    @GetMapping("/my/followers")
    public Result<List<FollowVO>> myFollowers() {
        Long myId = UserContext.requireUserId();
        return Result.success(followService.getFollowers(myId));
    }

    /** 用户的关注和粉丝数 */
    @GetMapping("/user/{userId}/count")
    public Result<Map<String, Long>> count(@PathVariable Long userId) {
        Map<String, Long> map = new HashMap<>();
        map.put("followingCount", followService.countFollowing(userId));
        map.put("followerCount", followService.countFollowers(userId));
        return Result.success(map);
    }
}
