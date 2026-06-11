package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class AssessmentDTO {

    /** SAS 或 SDS */
    @NotBlank(message = "测评类型不能为空")
    private String type;

    /** 20 道题，每题 1–4 分 */
    @NotNull(message = "答案不能为空")
    @Size(min = 20, max = 20, message = "须作答 20 道题")
    private List<Integer> answers;
}
