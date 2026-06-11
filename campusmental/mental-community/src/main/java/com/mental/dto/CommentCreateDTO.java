package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CommentCreateDTO {

    @NotNull(message = "postId 不能为空")
    private Long postId;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}
