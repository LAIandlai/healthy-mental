package com.mental.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppointmentNotifyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long appointmentId;

    /** 时段描述，如 2026-04-14 09:00-10:00 */
    private String slotTime;
}
