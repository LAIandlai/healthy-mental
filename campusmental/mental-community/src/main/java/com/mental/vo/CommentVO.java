package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {

    private Long id;

    private String content;

    private LocalDateTime createTime;

    /** 评论不匿名，展示用户昵称 */
    private String userName;

    /** 评论始终非匿名 */
    private Boolean isAnonymous;
}
