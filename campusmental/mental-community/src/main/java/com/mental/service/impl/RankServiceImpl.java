package com.mental.service.impl;

import com.mental.dto.WeekLikeAggRow;
import com.mental.entity.Post;
import com.mental.entity.User;
import com.mental.mapper.LikeRecordMapper;
import com.mental.mapper.PostMapper;
import com.mental.mapper.UserMapper;
import com.mental.service.RankService;
import com.mental.vo.PostRankVO;
import com.mental.vo.RankVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RankServiceImpl implements RankService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    /** ZSet：member=userId 字符串，score=本周点赞数 */
    private static final String RANK_ZSET_KEY = "mental:rank:like:week";

    /** 标记本周榜单已计算（含零点赞场景），避免冷启动反复打库 */
    private static final String RANK_READY_KEY = "mental:rank:like:week:ready";

    private static final long CACHE_TTL_DAYS = 7;

    private final LikeRecordMapper likeRecordMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final StringRedisTemplate stringRedisTemplate;

    public RankServiceImpl(LikeRecordMapper likeRecordMapper,
                           UserMapper userMapper,
                           PostMapper postMapper,
                           StringRedisTemplate stringRedisTemplate) {
        this.likeRecordMapper = likeRecordMapper;
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public List<RankVO> getWeekRank(int topN) {
        if (topN <= 0) {
            return Collections.emptyList();
        }
        if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(RANK_READY_KEY))) {
            refreshWeekLikeRank();
        }

        Set<ZSetOperations.TypedTuple<String>> tuples = stringRedisTemplate.opsForZSet()
                .reverseRangeWithScores(RANK_ZSET_KEY, 0, (long) topN - 1);
        if (tuples == null || tuples.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> userIds = tuples.stream()
                .map(ZSetOperations.TypedTuple::getValue)
                .filter(Objects::nonNull)
                .map(Long::parseLong)
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<User> users = userMapper.selectList(Wrappers.<User>lambdaQuery().in(User::getId, userIds));
        Map<Long, String> nickMap = users.stream().collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));

        List<RankVO> list = new ArrayList<>(tuples.size());
        for (ZSetOperations.TypedTuple<String> t : tuples) {
            if (t.getValue() == null || t.getScore() == null) {
                continue;
            }
            Long uid = Long.parseLong(t.getValue());
            RankVO vo = new RankVO();
            vo.setUserId(uid);
            vo.setNickname(nickMap.getOrDefault(uid, "用户"));
            vo.setLikeCount(t.getScore().longValue());
            list.add(vo);
        }
        return list;
    }

    @Override
    public void refreshWeekLikeRank() {
        LocalDateTime weekStart = LocalDate.now(ZONE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay();
        LocalDateTime weekEndExclusive = weekStart.plusWeeks(1);

        List<WeekLikeAggRow> rows = likeRecordMapper.selectWeekLikeCountByPostAuthor(weekStart, weekEndExclusive);

        stringRedisTemplate.delete(RANK_ZSET_KEY);
        for (WeekLikeAggRow row : rows) {
            if (row.getUserId() == null || row.getLikeCount() == null) {
                continue;
            }
            stringRedisTemplate.opsForZSet().add(RANK_ZSET_KEY, row.getUserId().toString(), row.getLikeCount().doubleValue());
        }
        stringRedisTemplate.expire(RANK_ZSET_KEY, CACHE_TTL_DAYS, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set(RANK_READY_KEY, "1", CACHE_TTL_DAYS, TimeUnit.DAYS);
    }

    @Override
    public List<PostRankVO> getPostRank(int topN) {
        if (topN <= 0) {
            return Collections.emptyList();
        }
        List<Post> posts = postMapper.selectList(Wrappers.<Post>lambdaQuery()
                .orderByDesc(Post::getLikeCount)
                .last("LIMIT " + topN));
        if (posts.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> authorIds = posts.stream().map(Post::getUserId).distinct().collect(Collectors.toList());
        Map<Long, String> nickMap = userMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));

        return posts.stream().map(p -> {
            PostRankVO vo = new PostRankVO();
            vo.setPostId(p.getId());
            vo.setTitle(p.getTitle());
            vo.setLikeCount(p.getLikeCount());
            vo.setCommentCount(p.getCommentCount());
            vo.setCreateTime(p.getCreateTime());
            vo.setIsAnonymous(p.getIsAnonymous());
            if (Boolean.TRUE.equals(p.getIsAnonymous())) {
                vo.setAuthorName("匿名用户");
            } else {
                vo.setAuthorName(nickMap.getOrDefault(p.getUserId(), "用户"));
            }
            return vo;
        }).collect(Collectors.toList());
    }
}
