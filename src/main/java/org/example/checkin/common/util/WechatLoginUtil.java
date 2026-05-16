package org.example.checkin.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.example.checkin.common.exception.BusinessException;
import org.example.checkin.model.dto.WechatLoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 微信小程序登录工具类
 */
@Component
public class WechatLoginUtil {
    @Value("${wechat.appid}")
    private String appid;
    @Value("${wechat.secret}")
    private String secret;

    @Autowired
    private  ObjectMapper objectMapper;


    // 微信官方code2Session接口地址
    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final OkHttpClient okHttpClient = new OkHttpClient();

    /**
     * 调用微信接口，换取openid和session_key
     * @param code 前端传的临时登录code
     */
    public WechatLoginResponse getWechatUserInfo(String code) {
        // 拼接请求URL
        String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                CODE2SESSION_URL, appid, secret, code);
        Request request = new Request.Builder().url(url).get().build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String responseBody = response.body().string();
                // 解析JSON为实体类
                WechatLoginResponse loginResponse = objectMapper.readValue(responseBody, WechatLoginResponse.class);
                // 检查错误码
                if (loginResponse.getErrcode() != null && loginResponse.getErrcode() != 0) {
                    throw new BusinessException(400, "微信登录失败：" + loginResponse.getErrmsg());
                }
                return loginResponse;
            }
        } catch (IOException e) {
            throw new BusinessException("调用微信登录接口异常：" + e.getMessage());
        }
        throw new BusinessException("微信登录接口返回空");
    }
}