package com.mental.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.common.BusinessException;
import com.mental.dto.AssessmentDTO;
import com.mental.entity.Assessment;
import com.mental.mapper.AssessmentMapper;
import com.mental.service.AssessmentService;
import com.mental.vo.AssessmentResultVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssessmentServiceImpl implements AssessmentService {

    public static final String TYPE_SAS = "SAS";
    public static final String TYPE_SDS = "SDS";

    private final AssessmentMapper assessmentMapper;

    public AssessmentServiceImpl(AssessmentMapper assessmentMapper) {
        this.assessmentMapper = assessmentMapper;
    }

    @Override
    public AssessmentResultVO submitAssessment(AssessmentDTO dto, Long userId) {
        String type = dto.getType();
        if (!TYPE_SAS.equals(type) && !TYPE_SDS.equals(type)) {
            throw new BusinessException("测评类型须为 SAS 或 SDS");
        }
        List<Integer> answers = dto.getAnswers();
        if (answers == null || answers.size() != 20) {
            throw new BusinessException("须作答 20 道题");
        }
        for (Integer a : answers) {
            if (a == null || a < 1 || a > 4) {
                throw new BusinessException("每题分数须为 1–4");
            }
        }

        int raw = answers.stream().mapToInt(Integer::intValue).sum();
        int standard = (int) Math.round(raw * 1.25);
        String level = TYPE_SAS.equals(type) ? sasLevel(standard) : sdsLevel(standard);

        Assessment row = new Assessment();
        row.setUserId(userId);
        row.setType(type);
        row.setScore(standard);
        row.setResult(level);
        assessmentMapper.insert(row);

        return toVO(row);
    }

    @Override
    public List<AssessmentResultVO> listHistory(Long userId) {
        List<Assessment> list = assessmentMapper.selectList(
                Wrappers.<Assessment>lambdaQuery()
                        .eq(Assessment::getUserId, userId)
                        .orderByDesc(Assessment::getCreateTime));
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    /** SAS 标准分：小于 50 正常，50–59 轻度，60–69 中度，70 及以上重度 */
    private static String sasLevel(int standardScore) {
        if (standardScore < 50) {
            return "正常";
        }
        if (standardScore < 60) {
            return "轻度";
        }
        if (standardScore < 70) {
            return "中度";
        }
        return "重度";
    }

    /** SDS 标准分（国内常用划界）：小于 53 正常，53–62 轻度，63–72 中度，73 及以上重度 */
    private static String sdsLevel(int standardScore) {
        if (standardScore < 53) {
            return "正常";
        }
        if (standardScore < 63) {
            return "轻度";
        }
        if (standardScore < 73) {
            return "中度";
        }
        return "重度";
    }

    private AssessmentResultVO toVO(Assessment a) {
        AssessmentResultVO vo = new AssessmentResultVO();
        vo.setId(a.getId());
        vo.setType(a.getType());
        vo.setTotalScore(a.getScore());
        vo.setResult(a.getResult());
        vo.setCreateTime(a.getCreateTime());
        return vo;
    }
}
