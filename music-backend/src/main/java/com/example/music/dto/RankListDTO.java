package com.example.music.dto;

import lombok.Data;

import java.util.List;

@Data
public class RankListDTO {
    private Long id;
    private String title;
    private String cover;
    private String type;
    private String description;
    private String updateTime;
    private List<RankSongDTO> songs;
}
