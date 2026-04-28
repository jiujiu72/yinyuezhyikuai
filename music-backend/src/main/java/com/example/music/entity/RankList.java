package com.example.music.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("rank_list")
public class RankList {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String cover;
    private String type;
    private String description;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;
}
