package com.mental.service;

import com.mental.vo.RankVO;

import java.util.List;

public interface RankService {

    List<RankVO> getWeekRank(int topN);

    /**
     * 按当前自然周（周一至下周周一 0 点）统计点赞并写入 Redis ZSet，供定时任务与冷启动补偿调用。
     */
    void refreshWeekLikeRank();
}
