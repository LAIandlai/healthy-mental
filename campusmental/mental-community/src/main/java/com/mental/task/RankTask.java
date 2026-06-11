package com.mental.task;

import com.mental.service.RankService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RankTask {

    private final RankService rankService;

    public RankTask(RankService rankService) {
        this.rankService = rankService;
    }

    /** 每周一 0:00（Asia/Shanghai）重建本周心理能量榜缓存 */
    @Scheduled(cron = "0 0 0 ? * MON", zone = "Asia/Shanghai")
    public void rebuildWeekLikeRank() {
        rankService.refreshWeekLikeRank();
    }
}
