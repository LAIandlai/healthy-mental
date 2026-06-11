package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.service.LikeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/post/{postId}")
    public Result<Void> togglePostLike(@PathVariable Long postId) {
        Long userId = UserContext.requireUserId();
        likeService.toggleLike(postId, userId);
        return Result.success(null);
    }

    @GetMapping("/post/{postId}/status")
    public Result<Boolean> getLikeStatus(@PathVariable Long postId) {
        Long userId = UserContext.requireUserId();
        return Result.success(likeService.getLikeStatus(postId, userId));
    }
}
