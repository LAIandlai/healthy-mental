package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.dto.AppointmentDTO;
import com.mental.dto.AppointmentNotifyDTO;
import com.mental.dto.AppointmentUpdateDTO;
import com.mental.entity.Appointment;
import com.mental.entity.Counselor;
import com.mental.entity.CounselorSlot;
import com.mental.entity.User;
import com.mental.common.BusinessException;
import com.mental.mapper.AppointmentMapper;
import com.mental.mapper.CounselorMapper;
import com.mental.mapper.CounselorSlotMapper;
import com.mental.mapper.UserMapper;
import com.mental.mq.MessageSender;
import com.mental.service.AppointmentService;
import com.mental.vo.AppointmentAllVO;
import com.mental.vo.AppointmentMyVO;
import com.mental.websocket.MentalWebSocketHandler;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private static final String IDEMPOTENT_PREFIX = "mental:idempotent:appoint:";
    private static final String LOCK_PREFIX = "mental:lock:counselor:slot:";

    private final AppointmentMapper appointmentMapper;
    private final CounselorSlotMapper counselorSlotMapper;
    private final CounselorMapper counselorMapper;
    private final UserMapper userMapper;
    private final RedissonClient redissonClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final MentalWebSocketHandler mentalWebSocketHandler;
    private final MessageSender messageSender;

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper,
                                  CounselorSlotMapper counselorSlotMapper,
                                  CounselorMapper counselorMapper,
                                  UserMapper userMapper,
                                  RedissonClient redissonClient,
                                  StringRedisTemplate stringRedisTemplate,
                                  MentalWebSocketHandler mentalWebSocketHandler,
                                  MessageSender messageSender) {
        this.appointmentMapper = appointmentMapper;
        this.counselorSlotMapper = counselorSlotMapper;
        this.counselorMapper = counselorMapper;
        this.userMapper = userMapper;
        this.redissonClient = redissonClient;
        this.stringRedisTemplate = stringRedisTemplate;
        this.mentalWebSocketHandler = mentalWebSocketHandler;
        this.messageSender = messageSender;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment reserve(AppointmentDTO dto) {
        Long userId = dto.getUserId();
        Long slotId = dto.getSlotId();
        String idempotentKey = IDEMPOTENT_PREFIX + userId + ":" + slotId;

        Boolean idemOk = stringRedisTemplate.opsForValue().setIfAbsent(idempotentKey, "1", 5, TimeUnit.MINUTES);
        if (!Boolean.TRUE.equals(idemOk)) {
            throw new BusinessException("请勿重复预约");
        }

        RLock lock = redissonClient.getLock(LOCK_PREFIX + slotId);
        try {
            boolean lockOk = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!lockOk) {
                throw new BusinessException("系统繁忙，请稍后再试");
            }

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
            appointment.setCreateTime(LocalDateTime.now());
            appointmentMapper.insert(appointment);

            int updateRows = counselorSlotMapper.update(null,
                    Wrappers.<CounselorSlot>lambdaUpdate()
                            .eq(CounselorSlot::getId, slotId)
                            .lt(CounselorSlot::getReservedCount, slot.getMaxCount())
                            .setSql("reserved_count = reserved_count + 1"));
            if (updateRows != 1) {
                throw new BusinessException("该时段已约满");
            }
            mentalWebSocketHandler.sendMessageToUser(userId, "预约成功，请准时咨询");

            // 通知对应咨询师
            Counselor counselor = counselorMapper.selectById(slot.getCounselorId());
            if (counselor != null && counselor.getUserId() != null) {
                mentalWebSocketHandler.sendMessageToUser(
                        counselor.getUserId(),
                        "您有一个新的预约，时段：" + formatSlotTime(slot));
            }

            AppointmentNotifyDTO notifyDto = new AppointmentNotifyDTO();
            notifyDto.setUserId(userId);
            notifyDto.setAppointmentId(appointment.getId());
            notifyDto.setSlotTime(formatSlotTime(slot));
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        try {
                            messageSender.sendAppointmentSuccess(notifyDto);
                        } catch (Exception e) {
                            log.warn("预约成功异步通知投递失败，不影响预约结果", e);
                        }
                    }
                });
            } else {
                try {
                    messageSender.sendAppointmentSuccess(notifyDto);
                } catch (Exception e) {
                    log.warn("预约成功异步通知投递失败，不影响预约结果", e);
                }
            }

            return appointment;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("预约请求被中断");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            stringRedisTemplate.delete(idempotentKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(AppointmentUpdateDTO dto, Long userId) {
        Integer newStatus = dto.getStatus();
        if (newStatus == null || (newStatus != 1 && newStatus != 2)) {
            throw new BusinessException("状态无效");
        }

        Appointment apt = appointmentMapper.selectById(dto.getAppointmentId());
        if (apt == null) {
            throw new BusinessException("预约不存在");
        }
        if (!canManageAppointment(apt, userId)) {
            throw new BusinessException("无权操作该预约");
        }

        Integer oldStatus = apt.getStatus() == null ? 0 : apt.getStatus();
        if (oldStatus.equals(newStatus)) {
            return;
        }

        if (newStatus == 1) {
            if (oldStatus == 2) {
                throw new BusinessException("已取消的预约不可标记为已完成");
            }
            apt.setStatus(1);
            appointmentMapper.updateById(apt);
            return;
        }

        // 取消
        if (oldStatus == 1) {
            throw new BusinessException("已完成的预约不可取消");
        }
        if (oldStatus == 2) {
            return;
        }

        Long slotId = apt.getSlotId();
        if (slotId == null) {
            throw new BusinessException("预约缺少时段信息");
        }

        RLock lock = redissonClient.getLock(LOCK_PREFIX + slotId);
        try {
            boolean lockOk = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!lockOk) {
                throw new BusinessException("系统繁忙，请稍后再试");
            }

            int rows = counselorSlotMapper.update(null,
                    Wrappers.<CounselorSlot>lambdaUpdate()
                            .eq(CounselorSlot::getId, slotId)
                            .gt(CounselorSlot::getReservedCount, 0)
                            .setSql("reserved_count = reserved_count - 1"));
            if (rows != 1) {
                throw new BusinessException("释放时段名额失败");
            }

            apt.setStatus(2);
            appointmentMapper.updateById(apt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("操作被中断");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public List<AppointmentMyVO> listMyAppointments(Long userId) {
        List<Appointment> appointments = appointmentMapper.selectList(
                Wrappers.<Appointment>lambdaQuery()
                        .eq(Appointment::getUserId, userId)
                        .orderByDesc(Appointment::getCreateTime));
        if (appointments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> slotIds = appointments.stream().map(Appointment::getSlotId).distinct().collect(Collectors.toList());
        List<CounselorSlot> slots = counselorSlotMapper.selectList(
                Wrappers.<CounselorSlot>lambdaQuery().in(CounselorSlot::getId, slotIds));
        Map<Long, CounselorSlot> slotMap = slots.stream().collect(Collectors.toMap(CounselorSlot::getId, s -> s, (a, b) -> a));

        List<Long> counselorIds = slots.stream().map(CounselorSlot::getCounselorId).distinct().collect(Collectors.toList());
        Map<Long, String> counselorNameMap = counselorIds.isEmpty()
                ? Collections.emptyMap()
                : counselorMapper.selectList(Wrappers.<Counselor>lambdaQuery()
                        .in(Counselor::getId, counselorIds)).stream()
                .collect(Collectors.toMap(Counselor::getId, Counselor::getName, (a, b) -> a));

        return appointments.stream().map(appt -> {
            AppointmentMyVO vo = new AppointmentMyVO();
            vo.setId(appt.getId());
            vo.setUserId(appt.getUserId());
            vo.setSlotId(appt.getSlotId());
            vo.setOrderNo(appt.getOrderNo());
            vo.setStatus(appt.getStatus());
            vo.setCreateTime(appt.getCreateTime());

            CounselorSlot slot = slotMap.get(appt.getSlotId());
            if (slot != null) {
                vo.setCounselorId(slot.getCounselorId());
                vo.setCounselorName(counselorNameMap.getOrDefault(slot.getCounselorId(), "咨询师"));
                vo.setSlotDate(slot.getSlotDate());
                vo.setStartTime(slot.getStartTime());
                vo.setEndTime(slot.getEndTime());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentAllVO> listAllAppointments() {
        List<Appointment> appointments = appointmentMapper.selectList(
                Wrappers.<Appointment>lambdaQuery()
                        .orderByDesc(Appointment::getCreateTime));
        if (appointments.isEmpty()) {
            return Collections.emptyList();
        }

        // 收集所有 slotId
        List<Long> slotIds = appointments.stream()
                .map(Appointment::getSlotId).distinct().collect(Collectors.toList());
        List<CounselorSlot> slots = counselorSlotMapper.selectList(
                Wrappers.<CounselorSlot>lambdaQuery().in(CounselorSlot::getId, slotIds));
        Map<Long, CounselorSlot> slotMap = slots.stream()
                .collect(Collectors.toMap(CounselorSlot::getId, s -> s, (a, b) -> a));

        // 收集所有 counselorId
        List<Long> counselorIds = slots.stream()
                .map(CounselorSlot::getCounselorId).distinct().collect(Collectors.toList());
        Map<Long, Counselor> counselorMap = counselorIds.isEmpty()
                ? Collections.emptyMap()
                : counselorMapper.selectList(
                        Wrappers.<Counselor>lambdaQuery().in(Counselor::getId, counselorIds))
                .stream().collect(Collectors.toMap(Counselor::getId, c -> c, (a, b) -> a));

        // 收集所有 userId
        List<Long> userIds = appointments.stream()
                .map(Appointment::getUserId).distinct().collect(Collectors.toList());
        Map<Long, User> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectList(
                        Wrappers.<User>lambdaQuery().in(User::getId, userIds))
                .stream().collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        return appointments.stream().map(appt -> {
            AppointmentAllVO vo = new AppointmentAllVO();
            vo.setId(appt.getId());
            vo.setUserId(appt.getUserId());
            vo.setSlotId(appt.getSlotId());
            vo.setOrderNo(appt.getOrderNo());
            vo.setStatus(appt.getStatus());
            vo.setCreateTime(appt.getCreateTime());

            // 学生信息
            User user = userMap.get(appt.getUserId());
            if (user != null) {
                vo.setUserLoginId(user.getUserId());
                vo.setStudentName(user.getNickname());
            }

            // 咨询师和时段信息
            CounselorSlot slot = slotMap.get(appt.getSlotId());
            if (slot != null) {
                vo.setSlotDate(slot.getSlotDate());
                vo.setStartTime(slot.getStartTime());
                vo.setEndTime(slot.getEndTime());
                Counselor counselor = counselorMap.get(slot.getCounselorId());
                if (counselor != null) {
                    vo.setCounselorId(counselor.getId());
                    vo.setCounselorName(counselor.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private static String formatSlotTime(CounselorSlot slot) {
        if (slot.getSlotDate() == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(slot.getSlotDate());
        if (slot.getStartTime() != null && slot.getEndTime() != null) {
            sb.append(" ").append(slot.getStartTime()).append("-").append(slot.getEndTime());
        }
        return sb.toString();
    }

    private boolean canManageAppointment(Appointment apt, Long operatorId) {
        if (apt.getUserId() != null && apt.getUserId().equals(operatorId)) {
            return true;
        }
        User u = userMapper.selectById(operatorId);
        if (u == null || u.getRole() == null) {
            return false;
        }
        String role = u.getRole();
        return "admin".equalsIgnoreCase(role) || "counselor".equalsIgnoreCase(role);
    }
}
