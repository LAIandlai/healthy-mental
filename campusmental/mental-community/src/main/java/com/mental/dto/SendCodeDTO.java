package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SendCodeDTO {

    @NotBlank(message = "学号不能为空")
    private String studentId;
}
