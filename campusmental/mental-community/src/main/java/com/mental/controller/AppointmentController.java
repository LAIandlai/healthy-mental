package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.dto.AppointmentDTO;
import com.mental.dto.AppointmentUpdateDTO;
import com.mental.entity.Appointment;
import com.mental.common.BusinessException;
import com.mental.service.AppointmentService;
import com.mental.vo.AppointmentAllVO;
import com.mental.vo.AppointmentMyVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/reserve")
    public Result<Appointment> reserve(@Valid @RequestBody AppointmentDTO dto) {
        Long ctxUserId = UserContext.getUserId();
        if (ctxUserId != null && !ctxUserId.equals(dto.getUserId())) {
            throw new BusinessException("登录用户与请求中的 userId 不一致");
        }
        return Result.success(appointmentService.reserve(dto));
    }

    @PutMapping("/status")
    public Result<Void> updateStatus(@Valid @RequestBody AppointmentUpdateDTO dto) {
        Long userId = UserContext.requireUserId();
        appointmentService.updateStatus(dto, userId);
        return Result.success(null);
    }

    @GetMapping("/my")
    public Result<List<AppointmentMyVO>> myAppointments() {
        Long userId = UserContext.requireUserId();
        return Result.success(appointmentService.listMyAppointments(userId));
    }

    /**
     * 咨询师/管理员查看所有预约
     */
    @GetMapping("/all")
    public Result<List<AppointmentAllVO>> allAppointments() {
        String role = UserContext.requireRole();
        if (!"counselor".equals(role) && !"admin".equals(role)) {
            throw new BusinessException("无权查看所有预约，仅咨询师和管理员可访问");
        }
        return Result.success(appointmentService.listAllAppointments());
    }
}
