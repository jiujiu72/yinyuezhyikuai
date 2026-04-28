package com.example.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.music.entity.User;
import com.example.music.dto.LoginDTO;
import com.example.music.dto.RegisterDTO;
import com.example.music.common.Result;

import java.util.Map;

public interface UserService extends IService<User> {
    Result<Map<String, Object>> login(LoginDTO loginDTO);
    Result<String> register(RegisterDTO registerDTO);
}
