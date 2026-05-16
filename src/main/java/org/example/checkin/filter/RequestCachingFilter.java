package org.example.checkin.filter;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

/**
 * 把 HttpServletRequest 用 ContentCachingRequestWrapper 包裹，缓存请求体
 */
@Component
public class RequestCachingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        if (httpRequest instanceof ContentCachingRequestWrapper) {
            chain.doFilter(request, response);
        } else {
            ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(httpRequest);
            try {
                chain.doFilter(wrapped, response);
            } finally {
                // 可选：这里可以读取并处理缓存的请求体
                // byte[] buf = wrapped.getContentAsByteArray();
            }
        }
    }
}