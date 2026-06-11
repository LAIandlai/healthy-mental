package com.mental.dto;

import lombok.Data;

/**
 * 按帖子作者汇总的本周点赞次数（SQL 聚合结果）
 */
@Data
public class WeekLikeAggRow {

    private Long userId;

    private Long likeCount;
}
