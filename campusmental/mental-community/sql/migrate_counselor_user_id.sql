-- ============================================================
-- 数据库迁移脚本：为 counselor 表添加 user_id 关联
-- 执行方式（命令行）：
--   mysql -uroot -p mental_db < migrate_counselor_user_id.sql
-- 或在 MySQL 客户端中直接 source 本文件
-- ============================================================

USE mental_db;

-- 1. 添加 user_id 列（如果尚未存在）
-- MySQL 8.0 不支持 IF NOT EXISTS 对列，若列已存在会报错，可忽略
ALTER TABLE counselor
    ADD COLUMN user_id BIGINT DEFAULT NULL COMMENT '关联用户ID' AFTER id;

-- 2. 添加索引
ALTER TABLE counselor
    ADD KEY idx_counselor_user_id (user_id);

-- 3. 添加外键约束
ALTER TABLE counselor
    ADD CONSTRAINT fk_counselor_user
        FOREIGN KEY (user_id) REFERENCES user (id) ON DELETE SET NULL;

-- 4. 如果已有咨询师数据但未关联用户，可选执行以下语句创建对应的咨询师用户
--    并更新 user_id（根据实际情况调整登录ID和姓名）
-- INSERT INTO user (user_id, nickname, password, role)
-- VALUES ('counselor001', '王心怡',
--         '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
--         'counselor');
--
-- UPDATE counselor SET user_id = (SELECT id FROM user WHERE user_id = 'counselor001')
-- WHERE name = '王心怡' AND user_id IS NULL;

SELECT '迁移完成：counselor.user_id 列已添加' AS result;
