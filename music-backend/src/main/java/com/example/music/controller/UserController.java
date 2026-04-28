package com.example.music.controller;

import com.example.music.common.Result;
import com.example.music.dto.LoginDTO;
import com.example.music.dto.RegisterDTO;
import com.example.music.dto.UpdatePasswordDTO;
import com.example.music.dto.UpdateUserInfoDTO;
import com.example.music.dto.UserInfoDTO;
import com.example.music.entity.User;
import com.example.music.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        try {
            return userService.login(loginDTO);
        } catch (Exception e) {
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDTO registerDTO) {
        try {
            return userService.register(registerDTO);
        } catch (Exception e) {
            return Result.error("注册失败：" + e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<UserInfoDTO> getUserInfo(@AuthenticationPrincipal User user) {
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            return userService.getUserInfo(user.getId());
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @GetMapping("/info/{userId}")
    public Result<UserInfoDTO> getUserInfoById(@PathVariable Long userId, @AuthenticationPrincipal User currentUser) {
        try {
            return userService.getUserInfo(userId);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @PutMapping("/info")
    public Result<UserInfoDTO> updateUserInfo(@RequestBody UpdateUserInfoDTO updateUserInfoDTO, 
                                               @AuthenticationPrincipal User user) {
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            return userService.updateUserInfo(user.getId(), updateUserInfoDTO);
        } catch (Exception e) {
            return Result.error("更新用户信息失败：" + e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody UpdatePasswordDTO updatePasswordDTO,
                                         @AuthenticationPrincipal User user) {
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            return userService.updatePassword(user.getId(), updatePasswordDTO);
        } catch (Exception e) {
            return Result.error("修改密码失败：" + e.getMessage());
        }
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file,
                                       @AuthenticationPrincipal User user) {
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            return userService.uploadAvatar(user.getId(), file);
        } catch (Exception e) {
            return Result.error("上传头像失败：" + e.getMessage());
        }
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(@AuthenticationPrincipal User user) {
        if (user == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            return userService.getUserStats(user.getId());
        } catch (Exception e) {
            return Result.error("获取用户统计信息失败：" + e.getMessage());
        }
    }
}
