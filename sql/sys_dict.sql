CREATE TABLE `sys_dict` (
                            `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                            `type` VARCHAR(50) NOT NULL COMMENT '字典类型（如user_status、project_type、checkin_status）',
                            `value` VARCHAR(100) NOT NULL COMMENT '字典值（如1、2、3）',
                            `label` VARCHAR(100) NOT NULL COMMENT '字典标签（如正常、进行中、有效）',
                            `sort` INT NULL DEFAULT 0 COMMENT '排序号（数字越小越靠前）',
                            `deleted_at` DATETIME NULL DEFAULT NULL COMMENT '软删除时间（null=未删除）',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (`id`),
    -- 联合唯一索引：同一字典类型下，字典值不能重复
                            UNIQUE KEY `uk_type_value` (`type`, `value`) COMMENT '同一字典类型下值唯一',
    -- 普通索引：优化按类型查询字典的性能
                            KEY `idx_type` (`type`),
    -- 索引：支持软删除过滤查询
                            KEY `idx_deleted_at` (`deleted_at`),
    -- 索引：优化排序查询
                            KEY `idx_type_sort` (`type`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典表';



-- 插入性别字典（对应GenderEnum）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('gender', '0', '未知', 0),
                                                    ('gender', '1', '男', 1),
                                                    ('gender', '2', '女', 2);

-- 插入用户账号状态字典（对应StatusEnum）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('user_status', '0', '禁用', 0),
                                                    ('user_status', '1', '正常', 1),
                                                    ('user_status', '2', '锁定', 2);

-- 插入打卡项目类型字典（对应checkin_project表的type字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('project_type', '1', '普通打卡', 0),
                                                    ('project_type', '2', '目标打卡', 1),
                                                    ('project_type', '3', '计数打卡', 2);

-- 插入打卡项目状态字典（对应checkin_project表的status字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('project_status', '0', '已结束', 0),
                                                    ('project_status', '1', '进行中', 1),
                                                    ('project_status', '2', '暂停', 2);

-- 插入项目参与状态字典（对应project_participant表的status字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('participant_status', '0', '已退出', 0),
                                                    ('participant_status', '1', '参与中', 1);

-- 插入打卡记录状态字典（对应checkin_record表的status字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('checkin_status', '0', '无效', 0),
                                                    ('checkin_status', '1', '有效', 1);

-- 插入消息通知类型字典（对应message_notice表的type字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('message_type', '1', '打卡提醒', 0),
                                                    ('message_type', '2', '项目邀请', 1),
                                                    ('message_type', '3', '评论回复', 2),
                                                    ('message_type', '4', '连续打卡奖励', 3);

-- 插入项目公开状态字典（对应checkin_project表的is_public字段）
INSERT INTO sys_dict (type, value, label, sort) VALUES
                                                    ('project_public', '0', '私有', 0),
                                                    ('project_public', '1', '公开', 1);