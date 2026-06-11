package com.mental.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class AppointmentMyVO {

    private Long id;

    private Long userId;

    private Long slotId;

    private String orderNo;

    private Integer status;

    private LocalDateTime createTime;

    private Long counselorId;

    private String counselorName;

    private LocalDate slotDate;

    private LocalTime startTime;

    private LocalTime endTime;
}
