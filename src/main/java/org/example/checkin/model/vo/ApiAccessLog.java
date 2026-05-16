package org.example.checkin.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接口访问日志实体
 */
@Data
public class ApiAccessLog {
    /**
     * 请求ID（追踪单次请求）
     */
    private String requestId;
    /**
     * 请求路径（如/api/checkin/project/list）
     */
    private String requestPath;
    /**
     * 请求方法（GET/POST/PUT/DELETE）
     */
    private String requestMethod;
    /**
     * 请求参数（JSON格式）
     */
    private String requestParams;
    /**
     * 响应结果（JSON格式）
     */
    private String responseData;
    /**
     * 请求IP
     */
    private String clientIp;
    /**
     * 访问用户ID（如有登录）
     */
    private Long userId;
    /**
     * 请求耗时（毫秒）
     */
    private Long costTime;
    /**
     * 请求时间
     */
    private LocalDateTime requestTime;
    /**
     * 响应状态码（200/400/500等）
     */
    private Integer statusCode;
}