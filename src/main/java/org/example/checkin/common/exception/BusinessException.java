package org.example.checkin.common.exception;

import lombok.Data;

// 自定义业务异常（比如“今日已打卡”“目标不存在”）
@Data
public class BusinessException extends RuntimeException {
    private Integer code;

    public BusinessException(String msg) {
        super(msg);
        this.code = 400;
    }

    public BusinessException(Integer code, String msg) {
        super(msg);
        this.code = code;
    }
}