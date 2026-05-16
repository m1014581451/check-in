package org.example.checkin.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.checkin.common.context.UserContext;
import org.example.checkin.common.exception.BusinessException;
import org.example.checkin.common.util.JwtUtil;
import org.example.checkin.model.entity.User;
import org.example.checkin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    JwtUtil jwtUtil;

    @Autowired
    UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "未登录或token已过期");
        }
        // 将openid存入ThreadLocal，供后续业务层获取
        String openid = jwtUtil.getOpenidFromToken(token);
        if(openid==null){
            throw new BusinessException(401, "token无效，缺少openid");
        }
        User user = userService.getUserByOpenid(openid);
        if(user==null){
            throw new BusinessException(401, "用户不存在");
        }
        UserContext.setUser(userService.getUserByOpenid(openid));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清空ThreadLocal，避免内存泄漏
        UserContext.clear();
    }
}

