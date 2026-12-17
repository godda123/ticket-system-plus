package com.example.ticketsystemplus.interceptor;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.ticketsystemplus.exception.BusinessException;
import com.example.ticketsystemplus.util.JwtUtil;
import com.example.ticketsystemplus.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtAuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 1. 从请求头里取出 Authorization
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }

        // 2. 去掉前面的 "Bearer "（7 个字符），拿到真正的 Token 字符串
        String token = authHeader.substring(7);

        // 3. 校验并解析 Token，把 userId 放进当前线程的 UserContext
        try {
            Long userId = jwtUtil.parseUserId(token);
            UserContext.setUserId(userId);
            return true;
        } catch (JWTVerificationException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "登录已过期或令牌无效");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        // 4. 请求彻底结束后，清理 ThreadLocal，防止内存泄漏和用户信息串号
        UserContext.clear();
    }
}