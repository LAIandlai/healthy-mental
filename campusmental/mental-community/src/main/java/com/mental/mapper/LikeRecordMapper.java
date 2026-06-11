package com.mental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mental.dto.WeekLikeAggRow;
import com.mental.entity.LikeRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

public interface LikeRecordMapper extends BaseMapper<LikeRecord> {

    /**
     * 统计本周内（[start, end)）各帖子作者收到的点赞次数：like_record 关联 post，按 post.user_id 分组计数。
     */
    @Select("SELECT p.user_id AS userId, COUNT(*) AS likeCount FROM like_record lr "
            + "INNER JOIN post p ON lr.post_id = p.id "
            + "WHERE lr.create_time >= #{start} AND lr.create_time < #{end} "
            + "GROUP BY p.user_id")
    List<WeekLikeAggRow> selectWeekLikeCountByPostAuthor(@Param("start") LocalDateTime start,
                                                         @Param("end") LocalDateTime end);
}
