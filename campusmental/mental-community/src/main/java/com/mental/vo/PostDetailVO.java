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

    /** 当前用户是否已关注帖子作者 */
    private Boolean isFollowed;

    /** 当前用户是否已收藏该帖子 */
    private Boolean isFavorited;

    /** 作者关注数 */
    private Long authorFollowingCount;

    /** 作者粉丝数 */
    private Long authorFollowerCount;
}
