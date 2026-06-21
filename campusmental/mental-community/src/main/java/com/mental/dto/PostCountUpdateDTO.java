package com.mental.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 帖子计数异步更新消息体 — 通过 RabbitMQ 异步消费，削减主流程耗时。
 */
@Data
public class PostCountUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    private Long postId;

    /** 更新类型：like / unlike / comment */
    private String type;

    /** 增量（like=+1, unlike=-1, comment=+1） */
    private int delta;
}
