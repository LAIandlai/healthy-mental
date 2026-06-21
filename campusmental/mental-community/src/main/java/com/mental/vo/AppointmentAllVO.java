package com.mental.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 咨询师端查看所有预约的 VO（含学生信息）
 */
@Data
public class AppointmentAllVO {

    private Long id;
    private Long userId;
    private Long slotId;
    private String orderNo;
    private Integer status;

    // 学生信息
    private String userLoginId;
    private String studentName;

    // 咨询师信息
    private Long counselorId;
    private String counselorName;

    // 时段信息
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private LocalDateTime createTime;
}
