CREATE TABLE `checkin_statistics` (
                                      `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                      `project_id` BIGINT UNSIGNED NOT NULL COMMENT '打卡项目ID',
                                      `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
                                      `participant_id` BIGINT UNSIGNED NOT NULL COMMENT '参与记录ID',
                                      `total_checkin` INT NOT NULL DEFAULT 0 COMMENT '累计打卡次数',
                                      `continuous_days` INT NOT NULL DEFAULT 0 COMMENT '当前连续打卡天数',
                                      `max_continuous_days` INT NOT NULL DEFAULT 0 COMMENT '历史最长连续打卡天数',
                                      `completion_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '打卡完成率（%）',
                                      `last_checkin_time` DATETIME NULL DEFAULT NULL COMMENT '最后一次打卡时间',
                                      `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                      PRIMARY KEY (`id`),
                                      UNIQUE KEY `uk_user_project` (`user_id`, `project_id`),
                                      KEY `idx_participant_id` (`participant_id`),
                                      KEY `idx_continuous_days` (`continuous_days`),
    -- 外键关联
                                      CONSTRAINT `fk_stat_project` FOREIGN KEY (`project_id`) REFERENCES `checkin_project` (`id`) ON DELETE CASCADE,
                                      CONSTRAINT `fk_stat_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
                                      CONSTRAINT `fk_stat_participant` FOREIGN KEY (`participant_id`) REFERENCES `project_participant` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡统计量表';