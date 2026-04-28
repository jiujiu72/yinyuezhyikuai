package com.example.music.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class RankSongDTO extends SongDTO {
    private Integer rankNum;
    private Integer score;
}
