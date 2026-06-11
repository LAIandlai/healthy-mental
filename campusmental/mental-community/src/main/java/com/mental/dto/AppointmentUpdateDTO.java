package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class AppointmentUpdateDTO {

    @NotNull(message = "appointmentId 不能为空")
    private Long appointmentId;

    /** 1=已完成，2=取消 */
    @NotNull(message = "status 不能为空")
    @Min(1)
    @Max(2)
    private Integer status;
}
