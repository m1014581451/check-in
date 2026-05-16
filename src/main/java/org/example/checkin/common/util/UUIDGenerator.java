package org.example.checkin.common.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UUIDGenerator {
    // 生成标准格式UUID（带横线，如：550e8400-e29b-41d4-a716-446655440000）
    public static String generateV4UUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    // 生成无横线的UUID（数据库存储/前端展示更简洁）
    public static String generateV4UUIDWithoutHyphen() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "");
    }

}