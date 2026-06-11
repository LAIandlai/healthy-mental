package com.mental.controller;

import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.dto.AssessmentDTO;
import com.mental.service.AssessmentService;
import com.mental.vo.AssessmentResultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/assessment")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping("/submit")
    public Result<AssessmentResultVO> submit(@Valid @RequestBody AssessmentDTO dto) {
        Long userId = UserContext.requireUserId();
        return Result.success(assessmentService.submitAssessment(dto, userId));
    }

    @GetMapping("/history")
    public Result<List<AssessmentResultVO>> history() {
        Long userId = UserContext.requireUserId();
        return Result.success(assessmentService.listHistory(userId));
    }
}
