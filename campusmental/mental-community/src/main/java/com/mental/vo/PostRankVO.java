package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostRankVO {

    private Long postId;

    private String title;

    private String authorName;

    private Boolean isAnonymous;

    private Integer likeCount;

    private Integer commentCount;

    private LocalDateTime createTime;
}
