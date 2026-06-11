package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AppointmentDTO {

    @NotNull(message = "userId 不能为空")
    private Long userId;

    @NotNull(message = "slotId 不能为空")
    private Long slotId;
}
