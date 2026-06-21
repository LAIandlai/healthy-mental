-- ============================================================
-- 迁移：新增关注表、收藏表 + 测试用户数据
-- 密码统一为 123456 的 BCrypt 哈希
-- ============================================================

-- 新增关注表
CREATE TABLE IF NOT EXISTS `follow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `follower_id` BIGINT NOT NULL COMMENT '关注者用户ID',
    `following_id` BIGINT NOT NULL COMMENT '被关注者用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_following` (`follower_id`, `following_id`),
    KEY `idx_follower_id` (`follower_id`),
    KEY `idx_following_id` (`following_id`),
    CONSTRAINT `fk_follow_follower` FOREIGN KEY (`follower_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_follow_following` FOREIGN KEY (`following_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关注表';

-- 新增收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `post_id` BIGINT NOT NULL COMMENT '帖子ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_post` (`user_id`, `post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_post_id` (`post_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_favorite_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏表';

-- ============================================================
-- 测试用户（密码统一为 123456）
-- ============================================================

INSERT IGNORE INTO `user` (`id`, `user_id`, `nickname`, `password`, `avatar`, `role`, `create_time`, `update_time`) VALUES
(11, '01', '同学01', '123456', NULL, 'student', NOW(), NOW()),
(12, '02', '同学02', '123456', NULL, 'student', NOW(), NOW()),
(13, '03', '同学03', '123456', NULL, 'student', NOW(), NOW()),
(14, '11', '咨询师11', '123456', NULL, 'counselor', NOW(), NOW()),
(15, '12', '咨询师12', '123456', NULL, 'counselor', NOW(), NOW());

-- 为咨询师创建咨询师档案
INSERT IGNORE INTO `counselor` (`id`, `user_id`, `name`, `title`, `description`) VALUES
(3, 14, '咨询师11', '高级心理咨询师', '擅长青少年心理辅导与情绪管理。'),
(4, 15, '咨询师12', '资深心理治疗师', '擅长认知行为疗法与人际关系咨询。');

-- ============================================================
-- 测试帖子（用于排行榜展示，不同点赞数）
-- ============================================================
INSERT IGNORE INTO `post` (`id`, `user_id`, `is_anonymous`, `title`, `content`, `like_count`, `comment_count`, `create_time`) VALUES
(10, 11, 0, '今天心情很好，分享一些正能量', '最近坚持运动和学习，感觉整个人状态都提升了。希望大家也能保持积极心态！', 25, 5, '2026-06-08 10:00:00'),
(11, 12, 0, '如何缓解临近期末的焦虑？', '最近总是睡不好，脑子里全是考试。求有经验的同学们分享一下调节方法。', 18, 12, '2026-06-09 14:30:00'),
(12, 13, 1, '关于室友关系的一些思考', '这学期和室友相处得不太愉快，但又不知道该怎么沟通。', 15, 8, '2026-06-10 09:00:00'),
(13, 11, 0, '推荐一本心理自助好书', '《被讨厌的勇气》真的改变了我很多看法，强烈推荐给大家。', 10, 3, '2026-06-07 16:00:00');

-- ============================================================
-- 测试点赞记录（丰富本周排行数据）
-- 注意：需要存在 like_record 才能在排行榜中体现
-- ============================================================
INSERT IGNORE INTO `like_record` (`post_id`, `user_id`, `create_time`) VALUES
(10, 12, '2026-06-08 11:00:00'),
(10, 13, '2026-06-08 12:00:00'),
(10, 2, '2026-06-09 10:00:00'),
(10, 14, '2026-06-10 08:00:00'),
(11, 11, '2026-06-09 15:00:00'),
(11, 13, '2026-06-09 16:00:00'),
(11, 1, '2026-06-10 11:00:00'),
(12, 11, '2026-06-10 10:00:00'),
(12, 12, '2026-06-10 12:00:00'),
(13, 12, '2026-06-07 17:00:00'),
(13, 13, '2026-06-08 09:00:00');

-- 更新帖子点赞数以匹配
UPDATE `post` SET `like_count` = (SELECT COUNT(*) FROM `like_record` WHERE `like_record`.`post_id` = `post`.`id`);
