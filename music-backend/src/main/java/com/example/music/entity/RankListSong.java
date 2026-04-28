package com.example.music.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("rank_list_song")
public class RankListSong {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long rankListId;
    private Long songId;
    private Integer rankNum;
    private Integer score;
    private LocalDateTime createTime;
}
