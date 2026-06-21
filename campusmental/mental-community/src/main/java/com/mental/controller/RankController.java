package com.mental.controller;

import com.mental.common.Result;
import com.mental.service.RankService;
import com.mental.vo.PostRankVO;
import com.mental.vo.RankVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rank")
public class RankController {

    private final RankService rankService;

    public RankController(RankService rankService) {
        this.rankService = rankService;
    }

    @GetMapping("/week")
    public Result<List<RankVO>> weekRank(@RequestParam(defaultValue = "10") int topN) {
        return Result.success(rankService.getWeekRank(topN));
    }

    @GetMapping("/posts")
    public Result<List<PostRankVO>> postRank(@RequestParam(defaultValue = "10") int topN) {
        return Result.success(rankService.getPostRank(topN));
    }
}
