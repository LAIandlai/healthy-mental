package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.service.FavoriteService;
import com.mental.vo.FavoriteVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /** 收藏/取消收藏帖子，返回当前收藏状态 */
    @PostMapping("/post/{postId}")
    public Result<Map<String, Object>> toggle(@PathVariable Long postId) {
        Long userId = UserContext.requireUserId();
        boolean favorited = favoriteService.toggleFavorite(userId, postId);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return Result.success(result);
    }

    /** 查询是否已收藏 */
    @GetMapping("/post/{postId}/status")
    public Result<Boolean> status(@PathVariable Long postId) {
        Long userId = UserContext.requireUserId();
        return Result.success(favoriteService.isFavorited(userId, postId));
    }

    /** 我的收藏列表 */
    @GetMapping("/my")
    public Result<List<FavoriteVO>> myFavorites() {
        Long userId = UserContext.requireUserId();
        return Result.success(favoriteService.getMyFavorites(userId));
    }
}
