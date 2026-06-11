package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostVO {

    private Long id;

    private String title;

    private String content;

    private Integer likeCount;

    private Integer commentCount;

    private LocalDateTime createTime;

    /**
     * 匿名时显示「匿名用户」，否则显示用户昵称
     */
    private String authorName;

    private Boolean isAnonymous;
}
