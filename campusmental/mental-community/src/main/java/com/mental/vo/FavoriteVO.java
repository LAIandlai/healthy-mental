package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {

    private Long postId;

    private String title;

    private String content;

    private String authorName;

    private Integer likeCount;

    private Integer commentCount;

    private LocalDateTime createTime;

    private LocalDateTime favoriteTime;
}
