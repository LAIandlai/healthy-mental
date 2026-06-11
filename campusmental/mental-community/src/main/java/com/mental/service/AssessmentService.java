package com.mental.service;

import com.mental.dto.AssessmentDTO;
import com.mental.vo.AssessmentResultVO;

import java.util.List;

public interface AssessmentService {

    AssessmentResultVO submitAssessment(AssessmentDTO dto, Long userId);

    List<AssessmentResultVO> listHistory(Long userId);
}
