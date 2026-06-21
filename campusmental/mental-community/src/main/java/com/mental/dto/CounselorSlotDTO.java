package com.mental.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CounselorSlotDTO {

    /**
     * 更新时必传，创建时可不传
     */
    private Long id;

    @NotNull(message = "日期不能为空")
    private LocalDate slotDate;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    @NotNull(message = "最大预约人数不能为空")
    private Integer maxCount;
}
