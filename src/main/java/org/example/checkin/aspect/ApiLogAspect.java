package org.example.checkin.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AOP 接口请求响应日志记录切面
 * 拦截控制器层的所有接口请求，记录请求参数、响应结果、耗时等信息
 */
@Slf4j
@Aspect
@Component
public class ApiLogAspect {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private static final Set<String> SENSITIVE_HEADERS = new HashSet<>(Arrays.asList(
            "authorization", "token", "cookie", "set-cookie", "x-auth-token"
    ));
    
    private static final Set<String> SENSITIVE_PARAMS = new HashSet<>(Arrays.asList(
            "password", "secret", "token", "code", "session_key"
    ));

    @Pointcut("execution(public * org.example.checkin.controller..*.*(..))")
    public void apiLogPointcut() {
    }

    @Around("apiLogPointcut()")
    public Object aroundApiLog(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        
        HttpServletRequest request = attributes.getRequest();
        long startTime = System.currentTimeMillis();

        String requestUrl = request.getRequestURL().toString();
        String requestMethod = request.getMethod();
        String uri = request.getRequestURI();

        log.info(">>> API 请求开始 | {} {} | IP: {}", requestMethod, uri, getClientIp(request));
        log.debug("请求头信息: {}", getSafeHeaders(request));
        log.debug("请求参数: {}", getSafeParams(joinPoint, request));

        Object result;
        try {
            result = joinPoint.proceed();

            long costTime = System.currentTimeMillis() - startTime;
            
            if (costTime > 1000) {
                log.warn("<<< API 请求完成 | {} {} | 耗时: {}ms [慢请求]", requestMethod, uri, costTime);
            } else {
                log.info("<<< API 请求完成 | {} {} | 耗时: {}ms", requestMethod, uri, costTime);
            }
            
            log.debug("响应结果: {}", maskSensitiveData(result));
            
            return result;
        } catch (Throwable throwable) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("!!! API 请求异常 | {} {} | 耗时: {}ms | 异常: {}", 
                    requestMethod, uri, costTime, throwable.getMessage(), throwable);
            throw throwable;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private Map<String, String> getSafeHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String key = headerNames.nextElement();
            String value = request.getHeader(key);
            if (SENSITIVE_HEADERS.contains(key.toLowerCase())) {
                headers.put(key, "***MASKED***");
            } else {
                headers.put(key, value);
            }
        }
        return headers;
    }

    private Object getSafeParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        try {
            String requestBody = "";
            if (request instanceof ContentCachingRequestWrapper) {
                byte[] buf = ((ContentCachingRequestWrapper) request).getContentAsByteArray();
                if (buf != null && buf.length > 0) {
                    String charset = request.getCharacterEncoding() != null ? 
                            request.getCharacterEncoding() : StandardCharsets.UTF_8.name();
                    requestBody = new String(buf, charset);
                }
            } else {
                for (Object arg : joinPoint.getArgs()) {
                    if (arg != null && !(arg instanceof HttpServletRequest)) {
                        requestBody = OBJECT_MAPPER.writeValueAsString(arg);
                        break;
                    }
                }
            }
            return maskSensitiveData(requestBody);
        } catch (Exception e) {
            return "无法解析请求参数";
        }
    }

    private Object maskSensitiveData(Object data) {
        if (data == null) {
            return null;
        }
        
        String jsonStr = data.toString();
        
        for (String sensitiveKey : SENSITIVE_PARAMS) {
            jsonStr = jsonStr.replaceAll(
                "(\"" + sensitiveKey + "\"\\s*:\\s*\")[^\"]*\"",
                "$1***MASKED***\""
            );
        }
        
        return jsonStr;
    }
}