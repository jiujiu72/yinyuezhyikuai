package com.example.music.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserDTO {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private String signature;
    private Integer level;
    private Integer experience;
    private Integer followerCount;
    private Integer followingCount;
    private Integer playCount;
    private Integer role;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
