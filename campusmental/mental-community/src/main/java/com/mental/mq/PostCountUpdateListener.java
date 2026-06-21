package com.mental.mq;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mental.dto.PostCountUpdateDTO;
import com.mental.entity.Post;
import com.mental.mapper.PostMapper;
import com.mental.service.CacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 异步消费帖子计数更新消息，更新 DB 后执行延迟双删。
 */
@Component
public class PostCountUpdateListener {

    private static final Logger log = LoggerFactory.getLogger(PostCountUpdateListener.class);

    private final PostMapper postMapper;
    private final CacheService cacheService;

    public PostCountUpdateListener(PostMapper postMapper, CacheService cacheService) {
        this.postMapper = postMapper;
        this.cacheService = cacheService;
    }

    @RabbitListener(queues = "post.count.update.queue")
    public void onPostCountUpdate(PostCountUpdateDTO dto) {
        try {
            Post post = postMapper.selectById(dto.getPostId());
            if (post == null) {
                log.warn("帖子 {} 不存在，跳过计数更新", dto.getPostId());
                return;
            }

            if ("comment".equals(dto.getType())) {
                postMapper.update(null,
                        Wrappers.<Post>lambdaUpdate()
                                .eq(Post::getId, dto.getPostId())
                                .setSql("comment_count = comment_count + " + dto.getDelta()));
            } else if ("like".equals(dto.getType())) {
                postMapper.update(null,
                        Wrappers.<Post>lambdaUpdate()
                                .eq(Post::getId, dto.getPostId())
                                .gt(dto.getDelta() < 0, Post::getLikeCount, 0)
                                .setSql("like_count = like_count + " + dto.getDelta()));
            }

            log.info("帖子 {} {} 计数更新完成, delta={}", dto.getPostId(), dto.getType(), dto.getDelta());

            // DB 更新完成后执行延迟第二删
            cacheService.delayedDoubleDelete(dto.getPostId());
        } catch (Exception e) {
            log.error("处理帖子计数更新消息失败: postId={}, type={}, delta={}",
                    dto.getPostId(), dto.getType(), dto.getDelta(), e);
            // 业务层不抛异常，避免消息无限重试；由日志监控兜底
        }
    }
}
