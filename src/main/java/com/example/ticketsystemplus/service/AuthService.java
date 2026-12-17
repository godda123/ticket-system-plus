package com.example.ticketsystemplus.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.ticketsystemplus.dto.AuthRequest;
import com.example.ticketsystemplus.entity.User;
import com.example.ticketsystemplus.exception.BusinessException;
import com.example.ticketsystemplus.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.ticketsystemplus.util.JwtUtil;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }
    public Long register(AuthRequest request) {
        // 1. 检查用户名是否已存在
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }

        // 2. 组装用户并加密密码
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // 3. 写入数据库，返回生成的用户 ID
        userMapper.insert(user);
        return user.getId();
    }

    public String login(AuthRequest request) {
        // 1. 按用户名查出数据库里的用户
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername());
        User user = userMapper.selectOne(wrapper);

        // 2. 用户不存在 或 密码不匹配，统一返回 401
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        // 3. 校验通过，签发 JWT Token
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }
}