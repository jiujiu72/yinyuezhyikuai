package com.example.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.music.common.Result;
import com.example.music.config.JwtUtil;
import com.example.music.dto.LoginDTO;
import com.example.music.dto.RegisterDTO;
import com.example.music.entity.User;
import com.example.music.mapper.UserMapper;
import com.example.music.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Result<Map<String, Object>> login(LoginDTO loginDTO) {
        if (!StringUtils.hasText(loginDTO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (!StringUtils.hasText(loginDTO.getPassword())) {
            return Result.error("密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("userId", user.getId());

        return Result.success(data);
    }

    @Override
    public Result<String> register(RegisterDTO registerDTO) {
        if (!StringUtils.hasText(registerDTO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (registerDTO.getUsername().length() < 2 || registerDTO.getUsername().length() > 20) {
            return Result.error("用户名长度应为2-20个字符");
        }
        if (!StringUtils.hasText(registerDTO.getPassword())) {
            return Result.error("密码不能为空");
        }
        if (registerDTO.getPassword().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            return Result.error("两次密码输入不一致");
        }
        if (!StringUtils.hasText(registerDTO.getEmail())) {
            return Result.error("邮箱不能为空");
        }
        if (!registerDTO.getEmail().matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
            return Result.error("邮箱格式不正确");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        User existUser = this.getOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        wrapper.clear();
        wrapper.eq(User::getEmail, registerDTO.getEmail());
        existUser = this.getOne(wrapper);
        if (existUser != null) {
            return Result.error("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        this.save(user);
        return Result.success("注册成功");
    }
}
