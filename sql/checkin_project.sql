CREATE TABLE `checkin_project` (
                                   `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '项目主键ID',
                                   `uuid` CHAR(36) NOT NULL COMMENT '项目唯一标识(UUID)',

    -- === 基础信息 ===
                                   `creator_id` BIGINT UNSIGNED NOT NULL COMMENT '创建人ID (关联 user.id)',
                                   `title` VARCHAR(100) NOT NULL COMMENT '项目标题',
                                   `description` VARCHAR(255) DEFAULT NULL COMMENT '项目描述',

    -- === 前端展示配置 (核心改造) ===
    -- 存储 'sport', 'study' 等 key，前端查字典渲染
                                   `icon_key` VARCHAR(32) NOT NULL DEFAULT 'default' COMMENT '图标Key (对应 app.js ICON_DICT)',
    -- 存储 'orange', 'blue' 等 key，前端查字典渲染
                                   `color_key` VARCHAR(32) NOT NULL DEFAULT 'blue' COMMENT '颜色Key (对应 app.js COLOR_DICT)',
                                   `cover_url` VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',

    -- === 打卡规则 ===
    -- 1: 习惯型 (只需打卡，target默认为1), 2: 数值型 (需达到 target_value)
                                   `rule_type` TINYINT NOT NULL DEFAULT 1 COMMENT '规则类型: 1-习惯, 2-数值',
                                   `target_value` INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '目标值 (习惯型=1, 数值型=具体数字)',
                                   `unit` VARCHAR(20) DEFAULT '' COMMENT '单位 (如: 次, km, 分钟)',

                                   `category` TINYINT NOT NULL DEFAULT 1 COMMENT '分类: 1-运动, 2-学习, 3-习惯, 4-工作',

    -- === 状态控制 ===
                                   `is_public` TINYINT NOT NULL DEFAULT 0 COMMENT '是否公开: 0-私有, 1-公开',
                                   `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-结束, 1-进行中, 2-暂停',

    -- === 时间范围 (使用 DATE 类型，兼容性好) ===
                                   `start_date` DATE NOT NULL COMMENT '开始日期',
                                   `end_date` DATE DEFAULT NULL COMMENT '结束日期 (NULL表示永久)',

    -- === 统计冗余字段 (提升列表页查询性能) ===
                                   `current_streak` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前连续天数',
                                   `max_streak` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '历史最高连续天数',
                                   `total_checkins` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '累计有效打卡次数',
                                   `last_checkin_date` DATE DEFAULT NULL COMMENT '最后一次打卡日期',

    -- === 系统字段 ===
                                   `deleted_at` DATETIME DEFAULT NULL COMMENT '软删除时间',
                                   `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                   PRIMARY KEY (`id`),
                                   UNIQUE KEY `uk_uuid` (`uuid`),
                                   KEY `idx_creator_status` (`creator_id`, `status`, `deleted_at`),
                                   KEY `idx_last_checkin` (`last_checkin_date`),

    -- 外键约束 (如果 user 表存在)
                                   CONSTRAINT `fk_proj_creator` FOREIGN KEY (`creator_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡项目定义表';

-- --------------------------------------------------------

ALTER TABLE checkin_project ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数';
NEW_FILE_CODE
-- ============================================
-- 简化打卡项目表结构
-- 移除：rule_type, target_value, unit
-- 新增：frequency, weekly_times
-- ============================================

-- 1. 删除不需要的字段
ALTER TABLE checkin_project
DROP COLUMN rule_type,
  DROP COLUMN target_value,
  DROP COLUMN unit;
ALTER TABLE checkin_project
DROP COLUMN current_streak,
DROP COLUMN max_streak;

-- 2. 新增打卡频率相关字段
ALTER TABLE checkin_project
    ADD COLUMN frequency TINYINT NOT NULL DEFAULT 0 COMMENT '打卡频率: 0=每天, 1=每周' AFTER category,
  ADD COLUMN weekly_times TINYINT NOT NULL DEFAULT 1 COMMENT '每周次数 (frequency=1时有效)' AFTER frequency;

-- 3. 更新分类注释（6大场景分类）
ALTER TABLE checkin_project
    MODIFY COLUMN category TINYINT NOT NULL DEFAULT 1 COMMENT '分类: 1-健康运动, 2-学习成长, 3-生活习惯, 4-工作效率, 5-创意兴趣, 6-社交关系';