package com.mental.vo;

import lombok.Data;

@Data
public class RankVO {

    private Long userId;

    private String nickname;

    /** 本周收到的点赞总数 */
    private Long likeCount;
}
