-- 2. 打卡记录表 (checkin_record)
-- 存储用户每日的具体打卡行为
-- --------------------------------------------------------
CREATE TABLE `checkin_record` (
                                  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `project_id` BIGINT UNSIGNED NOT NULL COMMENT '关联项目ID',
                                  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '打卡用户ID',

    -- 关联参与表，支持多人加入同一项目场景
    -- 如果是私有项目，此ID通常对应 creator 自己的参与记录
                                  `participant_id` BIGINT UNSIGNED NOT NULL COMMENT '关联 participant 表ID',

    -- === 核心时间字段 (改造重点) ===
                                  `checkin_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '精确打卡时间',
                                  `checkin_date` DATE NOT NULL COMMENT '打卡日期 (冗余字段，用于唯一索引和统计，兼容低版本MySQL)',

    -- === 打卡内容 ===
                                  `checkin_value` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '打卡数值 (习惯型填1或target，数值型填实际值)',
                                  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
                                  `media_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL (图片或视频)',

    -- === 状态 ===
                                  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-无效/撤销, 1-有效',

                                  `deleted_at` DATETIME DEFAULT NULL COMMENT '软删除时间',
                                  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                  PRIMARY KEY (`id`),

    -- 【关键】使用纯字段建立唯一索引，完美兼容 MySQL 5.x
    -- 确保同一用户、同一项目、同一天只能有一条有效记录 (业务层需配合 status 判断)
                                  UNIQUE KEY `uk_user_project_date` (`user_id`, `project_id`, `checkin_date`, `status`),

                                  KEY `idx_project_id` (`project_id`),
                                  KEY `idx_participant_id` (`participant_id`),
                                  KEY `idx_checkin_date` (`checkin_date`),
                                  KEY `idx_status` (`status`),

    -- 外键约束
                                  CONSTRAINT `fk_rec_project` FOREIGN KEY (`project_id`) REFERENCES `checkin_project` (`id`) ON DELETE CASCADE,
                                  CONSTRAINT `fk_rec_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
    -- 注意：如果有 participant 表，建议也加上外键:
    -- CONSTRAINT `fk_rec_participant` FOREIGN KEY (`participant_id`) REFERENCES `project_participant` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

