package com.example.ticketsystemplus.controller;

import com.example.ticketsystemplus.dto.AuthRequest;
import com.example.ticketsystemplus.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody AuthRequest request) {
        Long userId = authService.register(request);
        return Map.of(
                "message", "注册成功",
                "userId", userId
        );
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody AuthRequest request) {
        String token = authService.login(request);
        return Map.of(
                "message", "登录成功",
                "token", token
        );
    }
}