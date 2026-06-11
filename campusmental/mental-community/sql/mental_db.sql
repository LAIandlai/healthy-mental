-- 数据库: mental_db
-- 目标版本: MySQL 8.0.x
-- 字符集: utf8mb4，排序规则: utf8mb4_0900_ai_ci（MySQL 8.0 默认）

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS mental_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE mental_db;

DROP TABLE IF EXISTS `assessment`;
DROP TABLE IF EXISTS `appointment`;
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `like_record`;
DROP TABLE IF EXISTS `post`;
DROP TABLE IF EXISTS `counselor_slot`;
DROP TABLE IF EXISTS `counselor`;
DROP TABLE IF EXISTS `user`;

-- 1. 用户表
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` VARCHAR(32) NOT NULL COMMENT '用户ID（登录用）',
    `nickname` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '昵称',
    `password` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '密码(加密存储)，简易登录可为空串',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(32) NOT NULL DEFAULT 'student' COMMENT '角色',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- 2. 倾诉帖表
CREATE TABLE `post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '发帖用户',
    `is_anonymous` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否匿名',
    `title` VARCHAR(256) NOT NULL DEFAULT '' COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT NOT NULL DEFAULT 0 COMMENT '评论数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='倾诉帖表';

-- 3. 点赞记录表
CREATE TABLE `like_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `post_id` BIGINT NOT NULL COMMENT '帖子ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_like_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='点赞记录表';

-- 4. 评论表（comment 为 MySQL 保留字，使用反引号）
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `post_id` BIGINT NOT NULL COMMENT '帖子ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_comment_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论表';

-- 5. 心理咨询师表
CREATE TABLE `counselor` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
    `name` VARCHAR(64) NOT NULL COMMENT '姓名',
    `title` VARCHAR(128) DEFAULT NULL COMMENT '职称/头衔',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `description` TEXT COMMENT '简介',
    PRIMARY KEY (`id`),
    KEY `idx_counselor_user_id` (`user_id`),
    CONSTRAINT `fk_counselor_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='心理咨询师表';

-- 6. 咨询师时段表
CREATE TABLE `counselor_slot` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `counselor_id` BIGINT NOT NULL COMMENT '咨询师ID',
    `slot_date` DATE NOT NULL COMMENT '日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `max_count` INT NOT NULL DEFAULT 1 COMMENT '最大可预约人数',
    `reserved_count` INT NOT NULL DEFAULT 0 COMMENT '已预约人数',
    PRIMARY KEY (`id`),
    KEY `idx_counselor_date` (`counselor_id`, `slot_date`),
    CONSTRAINT `fk_slot_counselor` FOREIGN KEY (`counselor_id`) REFERENCES `counselor` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='咨询师时段表';

-- 7. 预约记录表
CREATE TABLE `appointment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `slot_id` BIGINT NOT NULL COMMENT '时段ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待咨询 1已完成 2取消',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_slot_id` (`slot_id`),
    CONSTRAINT `fk_appt_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_appt_slot` FOREIGN KEY (`slot_id`) REFERENCES `counselor_slot` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约记录表';

-- 8. 心理测评记录表
CREATE TABLE `assessment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` VARCHAR(16) NOT NULL COMMENT '测评类型 SAS/SDS',
    `score` INT NOT NULL COMMENT '得分',
    `result` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '结果说明',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_assessment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='心理测评记录表';

SET FOREIGN_KEY_CHECKS = 1;

-- ========== 示例数据 ==========
-- 2 个学生（密码为占位密文，实际应使用 BCrypt 等加密后入库）
INSERT INTO `user` (`id`, `user_id`, `nickname`, `password`, `avatar`, `role`, `create_time`, `update_time`) VALUES
(1, '2021001001', '林晓晨', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', NULL, 'student', '2026-04-01 10:00:00', '2026-04-01 10:00:00'),
(2, '2021002002', '周子墨', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', NULL, 'student', '2026-04-02 11:00:00', '2026-04-02 11:00:00');

-- 2 个咨询师用户（密码同为学生密码密文）
INSERT INTO `user` (`id`, `user_id`, `nickname`, `password`, `avatar`, `role`, `create_time`, `update_time`) VALUES
(3, 'counselor001', '王心怡', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', NULL, 'counselor', '2026-04-01 10:00:00', '2026-04-01 10:00:00'),
(4, 'counselor002', '陈远', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', NULL, 'counselor', '2026-04-01 10:00:00', '2026-04-01 10:00:00');

-- 2 个咨询师（关联用户记录）
INSERT INTO `counselor` (`id`, `user_id`, `name`, `title`, `avatar`, `description`) VALUES
(1, 3, '王心怡', '国家二级心理咨询师', NULL, '擅长情绪管理与学业压力疏导。'),
(2, 4, '陈远', '注册心理师', NULL, '擅长人际关系与焦虑议题。');

-- 2 个时段
INSERT INTO `counselor_slot` (`id`, `counselor_id`, `slot_date`, `start_time`, `end_time`, `max_count`, `reserved_count`) VALUES
(1, 1, '2026-04-15', '09:00:00', '10:00:00', 1, 0),
(2, 2, '2026-04-15', '14:00:00', '15:00:00', 1, 0);

-- 1 条帖子
INSERT INTO `post` (`id`, `user_id`, `is_anonymous`, `title`, `content`, `like_count`, `comment_count`, `create_time`) VALUES
(1, 1, 0, '最近考试压力有点大', '想和大家聊聊怎么调节复习节奏，有时会失眠。', 0, 0, '2026-04-10 15:30:00');

-- ========== 数据库迁移 SQL（已有数据库升级时执行） ==========
-- 迁移1：counselor 表添加 user_id 关联
-- ALTER TABLE `counselor` ADD COLUMN `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID' AFTER `id`;
-- ALTER TABLE `counselor` ADD KEY `idx_counselor_user_id` (`user_id`);
-- ALTER TABLE `counselor` ADD CONSTRAINT `fk_counselor_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL;
--
-- 迁移2：user 表 student_id 重命名为 user_id
-- ALTER TABLE `user` CHANGE COLUMN `student_id` `user_id` VARCHAR(32) NOT NULL COMMENT '用户ID（登录用）';
-- ALTER TABLE `user` DROP INDEX `uk_student_id`;
-- ALTER TABLE `user` ADD UNIQUE KEY `uk_user_id` (`user_id`);
