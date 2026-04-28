package com.example.music.dto;

import lombok.Data;

@Data
public class ReviewSongDTO {
    private Long songId;
    private Integer status;
    private String remark;
}
