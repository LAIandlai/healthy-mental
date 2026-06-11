package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDetailVO {

    private Long id;

    private String title;

    private String content;

    private Boolean isAnonymous;

    private Integer likeCount;

    private Integer commentCount;

    private LocalDateTime createTime;

    private AuthorVO author;

    private List<CommentVO> comments;
}
