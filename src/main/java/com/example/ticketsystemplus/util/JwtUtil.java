package com.example.ticketsystemplus.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret:ticket-system-dev-secret-key-change-in-prod}")
    private String secret;

    @Value("${jwt.expire-hours:24}")
    private long expireHours;

    // 1. 生成 Token（登录成功后调用）
    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + expireHours * 3600 * 1000);

        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("username", username)
                .withIssuedAt(now)
                .withExpiresAt(expireAt)
                .sign(Algorithm.HMAC256(secret));
    }

    // 2. 校验并解析 Token，取出 userId（拦截器校验登录态时调用）
    public Long parseUserId(String token) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);
        return Long.valueOf(jwt.getSubject());
    }
}