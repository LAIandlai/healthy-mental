package com.mental.service;

import com.mental.dto.AppointmentDTO;
import com.mental.dto.AppointmentUpdateDTO;
import com.mental.entity.Appointment;
import com.mental.vo.AppointmentAllVO;
import com.mental.vo.AppointmentMyVO;

import java.util.List;

public interface AppointmentService {

    Appointment reserve(AppointmentDTO dto);

    void updateStatus(AppointmentUpdateDTO dto, Long userId);

    List<AppointmentMyVO> listMyAppointments(Long userId);

    /**
     * 咨询师/管理员查看所有预约（含学生信息）
     */
    List<AppointmentAllVO> listAllAppointments();
}
