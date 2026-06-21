package com.mental.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.dto.CounselorSlotDTO;
import com.mental.entity.Counselor;
import com.mental.entity.CounselorSlot;
import com.mental.mapper.CounselorMapper;
import com.mental.mapper.CounselorSlotMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/counselor")
public class CounselorController {

    private final CounselorMapper counselorMapper;
    private final CounselorSlotMapper counselorSlotMapper;

    public CounselorController(CounselorMapper counselorMapper, CounselorSlotMapper counselorSlotMapper) {
        this.counselorMapper = counselorMapper;
        this.counselorSlotMapper = counselorSlotMapper;
    }

    // ==================== 咨询师列表（学生端查看） ====================

    @GetMapping("/list")
    public Result<List<Counselor>> listCounselors() {
        List<Counselor> list = counselorMapper.selectList(
                Wrappers.<Counselor>lambdaQuery().orderByAsc(Counselor::getId));
        return Result.success(list);
    }

    @GetMapping("/slot/list")
    public Result<List<CounselorSlot>> listSlots(@RequestParam Long counselorId) {
        List<CounselorSlot> slots = counselorSlotMapper.selectList(
                Wrappers.<CounselorSlot>lambdaQuery()
                        .eq(CounselorSlot::getCounselorId, counselorId)
                        .orderByAsc(CounselorSlot::getSlotDate)
                        .orderByAsc(CounselorSlot::getStartTime));
        return Result.success(slots);
    }

    // ==================== 咨询师自我管理 ====================

    /**
     * 获取当前登录咨询师的档案信息
     */
    @GetMapping("/me")
    public Result<Counselor> myProfile() {
        Counselor counselor = requireCurrentCounselor();
        return Result.success(counselor);
    }

    /**
     * 获取当前咨询师的所有时段
     */
    @GetMapping("/my-slots")
    public Result<List<CounselorSlot>> mySlots() {
        Counselor counselor = requireCurrentCounselor();
        List<CounselorSlot> slots = counselorSlotMapper.selectList(
                Wrappers.<CounselorSlot>lambdaQuery()
                        .eq(CounselorSlot::getCounselorId, counselor.getId())
                        .orderByAsc(CounselorSlot::getSlotDate)
                        .orderByAsc(CounselorSlot::getStartTime));
        return Result.success(slots);
    }

    /**
     * 创建新时段
     */
    @PostMapping("/slot/create")
    public Result<CounselorSlot> createSlot(@Valid @RequestBody CounselorSlotDTO dto) {
        Counselor counselor = requireCurrentCounselor();

        if (dto.getStartTime().compareTo(dto.getEndTime()) >= 0) {
            throw new BusinessException("开始时间必须早于结束时间");
        }

        CounselorSlot slot = new CounselorSlot();
        slot.setCounselorId(counselor.getId());
        slot.setSlotDate(dto.getSlotDate());
        slot.setStartTime(dto.getStartTime());
        slot.setEndTime(dto.getEndTime());
        slot.setMaxCount(dto.getMaxCount());
        slot.setReservedCount(0);
        counselorSlotMapper.insert(slot);
        return Result.success(slot);
    }

    /**
     * 更新时段
     */
    @PutMapping("/slot/update")
    public Result<CounselorSlot> updateSlot(@Valid @RequestBody CounselorSlotDTO dto) {
        Counselor counselor = requireCurrentCounselor();

        if (dto.getId() == null) {
            throw new BusinessException("时段ID不能为空");
        }

        CounselorSlot slot = counselorSlotMapper.selectById(dto.getId());
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (!slot.getCounselorId().equals(counselor.getId())) {
            throw new BusinessException("无权修改该时段");
        }

        if (dto.getStartTime().compareTo(dto.getEndTime()) >= 0) {
            throw new BusinessException("开始时间必须早于结束时间");
        }

        slot.setSlotDate(dto.getSlotDate());
        slot.setStartTime(dto.getStartTime());
        slot.setEndTime(dto.getEndTime());
        slot.setMaxCount(dto.getMaxCount());
        counselorSlotMapper.updateById(slot);
        return Result.success(slot);
    }

    /**
     * 删除时段（仅当无人预约时可删除）
     */
    @DeleteMapping("/slot/{slotId}")
    public Result<Void> deleteSlot(@PathVariable Long slotId) {
        Counselor counselor = requireCurrentCounselor();

        CounselorSlot slot = counselorSlotMapper.selectById(slotId);
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (!slot.getCounselorId().equals(counselor.getId())) {
            throw new BusinessException("无权删除该时段");
        }
        if (slot.getReservedCount() != null && slot.getReservedCount() > 0) {
            throw new BusinessException("该时段已有 " + slot.getReservedCount() + " 人预约，无法删除");
        }

        counselorSlotMapper.deleteById(slotId);
        return Result.success(null);
    }

    // ==================== 内部方法 ====================

    /**
     * 获取当前登录用户对应的咨询师档案，若非咨询师则抛异常
     */
    private Counselor requireCurrentCounselor() {
        Long userId = UserContext.requireUserId();
        String role = UserContext.getRole();
        if (role == null || (!"counselor".equals(role) && !"admin".equals(role))) {
            throw new BusinessException("仅咨询师可执行此操作");
        }

        Counselor counselor = counselorMapper.selectOne(
                Wrappers.<Counselor>lambdaQuery().eq(Counselor::getUserId, userId));
        if (counselor == null) {
            throw new BusinessException("咨询师档案不存在，请联系管理员");
        }
        return counselor;
    }
}
