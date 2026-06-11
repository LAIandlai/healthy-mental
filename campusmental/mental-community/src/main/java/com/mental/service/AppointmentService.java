package com.mental.service;

import com.mental.dto.AppointmentDTO;
import com.mental.dto.AppointmentUpdateDTO;
import com.mental.entity.Appointment;
import com.mental.vo.AppointmentMyVO;

import java.util.List;

public interface AppointmentService {

    Appointment reserve(AppointmentDTO dto);

    void updateStatus(AppointmentUpdateDTO dto, Long userId);

    List<AppointmentMyVO> listMyAppointments(Long userId);
}
