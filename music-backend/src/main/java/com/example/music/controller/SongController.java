package com.example.music.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.music.common.Result;
import com.example.music.dto.SongDTO;
import com.example.music.entity.User;
import com.example.music.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/song")
public class SongController {

    @Autowired
    private SongService songService;

    @GetMapping("/list")
    public Result<Page<SongDTO>> getSongsByPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword) {
        try {
            return songService.getSongsByPage(page, size, keyword);
        } catch (Exception e) {
            return Result.error("获取歌曲列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{songId}")
    public Result<SongDTO> getSongById(
            @PathVariable Long songId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.getSongById(songId, userId);
        } catch (Exception e) {
            return Result.error("获取歌曲详情失败：" + e.getMessage());
        }
    }

    @GetMapping("/recommend")
    public Result<List<SongDTO>> getRecommendSongs(
            @RequestParam(defaultValue = "10") Integer limit,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.getRecommendSongs(userId, limit);
        } catch (Exception e) {
            return Result.error("获取推荐歌曲失败：" + e.getMessage());
        }
    }

    @GetMapping("/daily-recommend")
    public Result<List<SongDTO>> getDailyRecommendSongs(
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.getDailyRecommendSongs(userId);
        } catch (Exception e) {
            return Result.error("获取每日推荐失败：" + e.getMessage());
        }
    }

    @GetMapping("/hot")
    public Result<List<SongDTO>> getHotSongs(
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            return songService.getHotSongs(limit);
        } catch (Exception e) {
            return Result.error("获取热门歌曲失败：" + e.getMessage());
        }
    }

    @GetMapping("/new")
    public Result<List<SongDTO>> getNewSongs(
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            return songService.getNewSongs(limit);
        } catch (Exception e) {
            return Result.error("获取新歌失败：" + e.getMessage());
        }
    }

    @PostMapping("/like/{songId}")
    public Result<Boolean> toggleLike(
            @PathVariable Long songId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.toggleLike(userId, songId);
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    @GetMapping("/liked")
    public Result<List<SongDTO>> getUserLikedSongs(
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.getUserLikedSongs(userId);
        } catch (Exception e) {
            return Result.error("获取收藏歌曲失败：" + e.getMessage());
        }
    }

    @PostMapping("/play/{songId}")
    public Result<Boolean> addPlayHistory(
            @PathVariable Long songId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.addPlayHistory(userId, songId);
        } catch (Exception e) {
            return Result.error("记录播放历史失败：" + e.getMessage());
        }
    }

    @GetMapping("/history")
    public Result<List<SongDTO>> getUserPlayHistory(
            @RequestParam(defaultValue = "50") Integer limit,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return songService.getUserPlayHistory(userId, limit);
        } catch (Exception e) {
            return Result.error("获取播放历史失败：" + e.getMessage());
        }
    }
}
