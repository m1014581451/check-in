CREATE TABLE `project_participant` (
                                       `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                       `project_id` BIGINT UNSIGNED NOT NULL COMMENT '打卡项目ID，关联checkin_project.id',
                                       `user_id` BIGINT UNSIGNED NOT NULL COMMENT '参与用户ID，关联user.id',
                                       `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
                                       `quit_time` DATETIME NULL DEFAULT NULL COMMENT '退出时间（null表示未退出）',
                                       `status` TINYINT NOT NULL DEFAULT 1 COMMENT '参与状态：0-已退出，1-参与中',
                                       `deleted_at` DATETIME NULL DEFAULT NULL COMMENT '软删除时间',
                                       `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (`id`),
    -- 联合唯一索引：一个用户只能参与一个项目一次（未退出状态）
                                       UNIQUE KEY `uk_project_user` (`project_id`, `user_id`, `status`) COMMENT '同一用户同一项目只能参与一次',
                                       KEY `idx_user_id` (`user_id`),
                                       KEY `idx_join_quit_time` (`join_time`, `quit_time`),
                                       KEY `idx_deleted_at` (`deleted_at`),
    -- 外键关联
                                       CONSTRAINT `fk_participant_project` FOREIGN KEY (`project_id`) REFERENCES `checkin_project` (`id`) ON DELETE CASCADE,
                                       CONSTRAINT `fk_participant_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目参与表';


ALTER TABLE project_participant
    ADD COLUMN current_streak INT DEFAULT 0 COMMENT '当前连续打卡天数',
ADD COLUMN max_streak INT DEFAULT 0 COMMENT '历史最大连续打卡天数';