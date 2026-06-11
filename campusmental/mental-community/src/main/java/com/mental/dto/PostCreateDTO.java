package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class PostCreateDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 256, message = "标题过长")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    /**
     * 是否匿名，默认 false
     */
    private Boolean isAnonymous = false;
}
