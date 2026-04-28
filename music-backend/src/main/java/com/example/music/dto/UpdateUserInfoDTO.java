package com.example.music.dto;

import lombok.Data;

@Data
public class UpdateUserInfoDTO {
    private String nickname;
    private String avatar;
    private String signature;
    private String email;
    private String phone;
}
