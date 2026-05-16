package org.example.checkin.model.dto;

import lombok.Data;

/**
 * 微信code2Session接口返回结果
 */
@Data
public class WechatLoginResponse {
    private String openid; // 用户唯一标识
    private String session_key; // 会话密钥
    private String unionid; // 跨小程序唯一标识（需开通权限）
    private Integer errcode; // 错误码
    private String errmsg; // 错误信息
}