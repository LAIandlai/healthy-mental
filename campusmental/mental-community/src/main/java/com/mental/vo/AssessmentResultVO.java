package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssessmentResultVO {

    private Long id;

    private String type;

    /** 标准分（粗分 × 1.25 四舍五入） */
    private Integer totalScore;

    /** 正常 / 轻度 / 中度 / 重度 */
    private String result;

    private LocalDateTime createTime;
}
