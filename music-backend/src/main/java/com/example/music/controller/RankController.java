package com.example.music.controller;

import com.example.music.common.Result;
import com.example.music.dto.RankListDTO;
import com.example.music.service.RankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rank")
public class RankController {

    @Autowired
    private RankService rankService;

    @GetMapping("/list")
    public Result<List<RankListDTO>> getAllRankLists() {
        try {
            return rankService.getAllRankLists();
        } catch (Exception e) {
            return Result.error("获取排行榜列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/type/{type}")
    public Result<RankListDTO> getRankListByType(@PathVariable String type) {
        try {
            return rankService.getRankListByType(type);
        } catch (Exception e) {
            return Result.error("获取排行榜失败：" + e.getMessage());
        }
    }

    @GetMapping("/{rankListId}")
    public Result<RankListDTO> getRankListById(@PathVariable Long rankListId) {
        try {
            return rankService.getRankListById(rankListId);
        } catch (Exception e) {
            return Result.error("获取排行榜失败：" + e.getMessage());
        }
    }
}
