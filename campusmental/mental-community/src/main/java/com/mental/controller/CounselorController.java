package com.mental.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.Result;
import com.mental.entity.Counselor;
import com.mental.entity.CounselorSlot;
import com.mental.mapper.CounselorMapper;
import com.mental.mapper.CounselorSlotMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
