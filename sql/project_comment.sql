CREATE TABLE `project_comment` (
                                   `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                   `project_id` BIGINT UNSIGNED NOT NULL COMMENT '打卡项目ID',
                                   `user_id` BIGINT UNSIGNED NOT NULL COMMENT '评论用户ID',
                                   `parent_id` BIGINT UNSIGNED NULL DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
                                   `content` TEXT NOT NULL COMMENT '评论内容',
                                   `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
                                   `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
                                   `deleted_at` DATETIME NULL DEFAULT NULL COMMENT '软删除时间',
                                   `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (`id`),
                                   KEY `idx_project_id` (`project_id`),
                                   KEY `idx_user_id` (`user_id`),
                                   KEY `idx_parent_id` (`parent_id`),
                                   KEY `idx_deleted_at` (`deleted_at`),
    -- 外键关联
                                   CONSTRAINT `fk_comment_project` FOREIGN KEY (`project_id`) REFERENCES `checkin_project` (`id`) ON DELETE CASCADE,
                                   CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目评论表';