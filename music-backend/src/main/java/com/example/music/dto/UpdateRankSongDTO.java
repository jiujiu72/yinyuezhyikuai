package com.example.music.dto;

import lombok.Data;

@Data
public class UpdateRankSongDTO {
    private Long rankListId;
    private Long songId;
    private Integer rankNum;
    private Integer score;
}
