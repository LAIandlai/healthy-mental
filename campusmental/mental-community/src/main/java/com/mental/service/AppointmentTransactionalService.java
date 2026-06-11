package com.mental.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.entity.Appointment;
import com.mental.entity.CounselorSlot;
import com.mental.common.BusinessException;
import com.mental.mapper.AppointmentMapper;
import com.mental.mapper.CounselorSlotMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 预约相关的数据库事务（与分布式锁解耦，避免在事务提交前释放锁）
 */
@Service
public class AppointmentTransactionalService {

    private final AppointmentMapper appointmentMapper;
    private final CounselorSlotMapper counselorSlotMapper;

    public AppointmentTransactionalService(AppointmentMapper appointmentMapper,
                                            CounselorSlotMapper counselorSlotMapper) {
        this.appointmentMapper = appointmentMapper;
        this.counselorSlotMapper = counselorSlotMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public String reserveInTransaction(Long userId, Long slotId) {
        CounselorSlot slot = counselorSlotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (slot.getReservedCount() >= slot.getMaxCount()) {
            throw new BusinessException("该时段已约满");
        }

        String orderNo = UUID.randomUUID().toString().replace("-", "") + System.currentTimeMillis();

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setSlotId(slotId);
        appointment.setOrderNo(orderNo);
        appointment.setStatus(0);
        appointmentMapper.insert(appointment);

        int rows = counselorSlotMapper.update(null,
                Wrappers.<CounselorSlot>lambdaUpdate()
                        .eq(CounselorSlot::getId, slotId)
                        .lt(CounselorSlot::getReservedCount, slot.getMaxCount())
                        .setSql("reserved_count = reserved_count + 1"));
        if (rows != 1) {
            throw new BusinessException("该时段已约满");
        }

        return orderNo;
    }
}
