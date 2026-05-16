CREATE TABLE `user` (
                        `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
                        `uuid` CHAR(36) NULL DEFAULT NULL COMMENT '用户唯一标识（外部使用）',
                        `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
                        `phone` CHAR(11) NULL DEFAULT NULL COMMENT '手机号',
                        `email` VARCHAR(100) NULL DEFAULT NULL COMMENT '邮箱',
                        `password` VARCHAR(64) NOT NULL COMMENT '密码（bcrypt加密，固定60字符）',
                        `nickname` VARCHAR(50) NULL DEFAULT NULL COMMENT '用户昵称',
                        `avatar` VARCHAR(255) NULL DEFAULT NULL COMMENT '头像URL',
                        `gender` TINYINT NULL DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
                        `birthday` DATE NULL DEFAULT NULL COMMENT '生日',
                        `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用，1-正常，2-锁定',
                        `deleted_at` DATETIME NULL DEFAULT NULL COMMENT '软删除：null-未删除，非null-删除时间',
                        `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `last_login_time` DATETIME NULL DEFAULT NULL COMMENT '最后登录时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`),
                        UNIQUE KEY `uk_uuid` (`uuid`),       -- 新增：uuid唯一约束
                        UNIQUE KEY `uk_phone` (`phone`),
                        UNIQUE KEY `uk_email` (`email`),
                        KEY `idx_status_deleted` (`status`, `deleted_at`),
                        KEY `idx_last_login_time` (`last_login_time`)
)  COMMENT='用户表';


ALTER TABLE `user` ADD COLUMN `openid` VARCHAR(100) NULL DEFAULT NULL COMMENT '微信小程序openid' AFTER `email`;
ALTER TABLE `user` ADD UNIQUE KEY `uk_openid` (`openid`); -- 保证openid唯一

