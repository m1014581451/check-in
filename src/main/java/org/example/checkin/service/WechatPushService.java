package org.example.checkin.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.example.checkin.mapper.CheckinRemindMapper;
import org.example.checkin.mapper.UserMapper;
import org.example.checkin.model.entity.CheckinRemind;
import org.example.checkin.model.entity.User;
import org.example.checkin.model.vo.CheckinRemindVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WechatPushService {
    
    private static final Logger log = LoggerFactory.getLogger(WechatPushService.class);
    
    @Value("${wechat.appid}")
    private String appid;
    
    @Value("${wechat.secret}")
    private String secret;
    
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String SEND_MESSAGE_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send";
    
    @Autowired
    private CheckinRemindService checkinRemindService;
    
    @Autowired
    private CheckinRemindMapper checkinRemindMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private String accessToken;
    private long tokenExpireTime = 0;
    
    private String getAccessToken() throws IOException {
        long currentTime = System.currentTimeMillis();
        
        if (accessToken != null && currentTime < tokenExpireTime) {
            return accessToken;
        }
        
        String url = String.format("%s?grant_type=client_credential&appid=%s&secret=%s",
                ACCESS_TOKEN_URL, appid, secret);
        
        Request request = new Request.Builder().url(url).get().build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String body = response.body().string();
                Map<String, Object> result = objectMapper.readValue(body, Map.class);
                
                accessToken = (String) result.get("access_token");
                int expiresIn = (Integer) result.get("expires_in");
                
                tokenExpireTime = currentTime + (expiresIn - 300) * 1000L;
                
                log.info("✅ 获取微信access_token成功");
                return accessToken;
            } else {
                throw new IOException("获取access_token失败: " + response.code());
            }
        }
    }
    
    @Scheduled(cron = "0 * * * * ?")
    public void sendRemindMessages() {
        try {
            String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            
            log.info("⏰ 开始检查 {} 的打卡提醒", currentTime);
            
            List<CheckinRemindVO> pendingReminds = checkinRemindService.getPendingReminds(currentTime);
            
            if (pendingReminds == null || pendingReminds.isEmpty()) {
                log.info("ℹ️ 当前时间没有待发送的提醒");
                return;
            }
            
            log.info("📤 发现 {} 条待发送提醒", pendingReminds.size());
            
            for (CheckinRemindVO remind : pendingReminds) {
                try {
                    sendSubscribeMessage(remind);
                    
                    checkinRemindService.updateLastRemindDate(remind.getId());
                    
                    log.info("✅ 提醒发送成功 | remindId: {} | userId: {}", 
                            remind.getId(), remind.getUserId());
                    
                } catch (Exception e) {
                    log.error("❌ 提醒发送失败 | remindId: {} | 错误: {}", 
                            remind.getId(), e.getMessage(), e);
                }
                
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
        } catch (Exception e) {
            log.error("⚠️ 定时任务执行异常: {}", e.getMessage(), e);
        }
    }
    
    private void sendSubscribeMessage(CheckinRemindVO remind) throws IOException {
        User user = userMapper.selectById(remind.getUserId());
        if (user == null || user.getOpenid() == null) {
            log.warn("⚠️ 用户不存在或未绑定openid | userId: {}", remind.getUserId());
            return;
        }
        
        String token = getAccessToken();
        
        Map<String, Object> message = new HashMap<>();
        message.put("touser", user.getOpenid());
        message.put("template_id", "你的模板ID");
        message.put("page", "pages/index/index");
        
        Map<String, Object> data = new HashMap<>();
        
        data.put("thing9", new HashMap<String, String>() {{
            put("value", remind.getProjectName());
        }});
        
        data.put("number2", new HashMap<String, String>() {{
            put("value", String.valueOf(remind.getWeekCheckinCount()));
        }});
        
        data.put("thing5", new HashMap<String, String>() {{
            put("value", remind.getProgressText());
        }});
        
        data.put("time10", new HashMap<String, String>() {{
            put("value", remind.getRemindTime());
        }});
        
        message.put("data", data);
        
        String jsonBody = objectMapper.writeValueAsString(message);
        String url = SEND_MESSAGE_URL + "?access_token=" + token;
        
        RequestBody body = RequestBody.create(
                jsonBody, MediaType.parse("application/json; charset=utf-8"));
        
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                Map<String, Object> result = objectMapper.readValue(responseBody, Map.class);
                
                Integer errcode = (Integer) result.get("errcode");
                if (errcode != null && errcode != 0) {
                    throw new IOException("微信API返回错误: " + result.get("errmsg"));
                }
            } else {
                throw new IOException("HTTP请求失败: " + response.code());
            }
        }
    }
}
