package com.example.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.music.entity.User;
import com.example.music.dto.LoginDTO;
import com.example.music.dto.RegisterDTO;
import com.example.music.dto.UpdatePasswordDTO;
import com.example.music.dto.UpdateUserInfoDTO;
import com.example.music.dto.UserInfoDTO;
import com.example.music.common.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface UserService extends IService<User> {
    Result<Map<String, Object>> login(LoginDTO loginDTO);
    Result<String> register(RegisterDTO registerDTO);
    Result<UserInfoDTO> getUserInfo(Long userId);
    Result<UserInfoDTO> updateUserInfo(Long userId, UpdateUserInfoDTO updateUserInfoDTO);
    Result<String> updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO);
    Result<String> uploadAvatar(Long userId, MultipartFile file);
    Result<Map<String, Object>> getUserStats(Long userId);
}
