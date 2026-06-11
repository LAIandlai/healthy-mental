package com.mental.service;

public interface LikeService {

    void toggleLike(Long postId, Long userId);

    boolean getLikeStatus(Long postId, Long userId);
}
