package com.example.ticketsystemplus.config;

import com.example.ticketsystemplus.interceptor.JwtAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    public WebConfig(JwtAuthInterceptor jwtAuthInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 只拦截 /orders/** 下的所有订单接口；/auth/** 和 /events/** 保持公开
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/orders/**");
    }
}
