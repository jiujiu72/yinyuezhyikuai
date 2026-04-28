package com.example.music.dto;

import lombok.Data;

@Data
public class SongDTO {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private String cover;
    private String url;
    private String lyrics;
    private Integer duration;
    private Integer playCount;
    private Integer likeCount;
    private Integer status;
    private Boolean isLiked;
}
