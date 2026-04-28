package com.example.music.dto;

import lombok.Data;

@Data
public class RankSongDTO extends SongDTO {
    private Integer rankNum;
    private Integer score;
}
