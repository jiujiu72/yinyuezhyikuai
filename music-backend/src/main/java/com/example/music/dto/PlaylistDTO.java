package com.example.music.dto;

import lombok.Data;

import java.util.List;

@Data
public class PlaylistDTO {
    private Long id;
    private Long userId;
    private String title;
    private String cover;
    private String description;
    private Integer playCount;
    private Integer collectCount;
    private Integer type;
    private Integer isPublic;
    private String createTime;
    private List<SongDTO> songs;
    private Integer songCount;
    private Boolean isCollected;
}
