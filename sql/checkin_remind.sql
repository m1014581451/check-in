
-- 打卡提醒表
CREATE TABLE IF NOT EXISTS `checkin_remind` (
                                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                `user_id` BIGINT NOT NULL COMMENT '用户ID',
                                                `project_id` BIGINT NOT NULL COMMENT '项目ID',
                                                `remind_time` VARCHAR(5) NOT NULL COMMENT '提醒时间（格式：HH:mm）',
    `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    `last_remind_date` DATE DEFAULT NULL COMMENT '最后提醒日期（避免重复提醒）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_project` (`user_id`, `project_id`, `deleted_at`) COMMENT '用户+项目唯一索引',
    KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
    KEY `idx_enabled` (`enabled`) COMMENT '启用状态索引'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡提醒表';
