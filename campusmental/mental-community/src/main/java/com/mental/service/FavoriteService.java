package com.mental.service;

import com.mental.vo.FavoriteVO;

import java.util.List;

public interface FavoriteService {

    /** 切换收藏/取消收藏，返回当前是否已收藏 */
    boolean toggleFavorite(Long userId, Long postId);

    /** 查询是否已收藏 */
    boolean isFavorited(Long userId, Long postId);

    /** 我的收藏列表 */
    List<FavoriteVO> getMyFavorites(Long userId);

    /** 收藏数 */
    long countFavorites(Long userId);
}
