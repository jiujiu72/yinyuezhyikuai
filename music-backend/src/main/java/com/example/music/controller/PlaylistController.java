package com.example.music.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.music.common.Result;
import com.example.music.dto.PlaylistDTO;
import com.example.music.dto.SongDTO;
import com.example.music.entity.User;
import com.example.music.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/playlist")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    @GetMapping("/list")
    public Result<Page<PlaylistDTO>> getPlaylistsByPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type) {
        try {
            return playlistService.getPlaylistsByPage(page, size, keyword, type);
        } catch (Exception e) {
            return Result.error("获取歌单列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{playlistId}")
    public Result<PlaylistDTO> getPlaylistById(
            @PathVariable Long playlistId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.getPlaylistById(playlistId, userId);
        } catch (Exception e) {
            return Result.error("获取歌单详情失败：" + e.getMessage());
        }
    }

    @GetMapping("/recommend")
    public Result<List<PlaylistDTO>> getRecommendPlaylists(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            return playlistService.getRecommendPlaylists(limit);
        } catch (Exception e) {
            return Result.error("获取推荐歌单失败：" + e.getMessage());
        }
    }

    @GetMapping("/hot")
    public Result<List<PlaylistDTO>> getHotPlaylists(
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            return playlistService.getHotPlaylists(limit);
        } catch (Exception e) {
            return Result.error("获取热门歌单失败：" + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<List<PlaylistDTO>> getUserPlaylists(
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.getUserPlaylists(userId);
        } catch (Exception e) {
            return Result.error("获取用户歌单失败：" + e.getMessage());
        }
    }

    @GetMapping("/collect")
    public Result<List<PlaylistDTO>> getUserCollectPlaylists(
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.getUserCollectPlaylists(userId);
        } catch (Exception e) {
            return Result.error("获取收藏歌单失败：" + e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<PlaylistDTO> createPlaylist(
            @RequestBody Map<String, String> params,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            String title = params.get("title");
            String description = params.get("description");
            return playlistService.createPlaylist(userId, title, description);
        } catch (Exception e) {
            return Result.error("创建歌单失败：" + e.getMessage());
        }
    }

    @PutMapping("/{playlistId}")
    public Result<String> updatePlaylist(
            @PathVariable Long playlistId,
            @RequestBody Map<String, String> params,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            String title = params.get("title");
            String description = params.get("description");
            String cover = params.get("cover");
            return playlistService.updatePlaylist(userId, playlistId, title, description, cover);
        } catch (Exception e) {
            return Result.error("更新歌单失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{playlistId}")
    public Result<String> deletePlaylist(
            @PathVariable Long playlistId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.deletePlaylist(userId, playlistId);
        } catch (Exception e) {
            return Result.error("删除歌单失败：" + e.getMessage());
        }
    }

    @PostMapping("/{playlistId}/add/{songId}")
    public Result<String> addSongToPlaylist(
            @PathVariable Long playlistId,
            @PathVariable Long songId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.addSongToPlaylist(userId, playlistId, songId);
        } catch (Exception e) {
            return Result.error("添加歌曲失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{playlistId}/remove/{songId}")
    public Result<String> removeSongFromPlaylist(
            @PathVariable Long playlistId,
            @PathVariable Long songId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.removeSongFromPlaylist(userId, playlistId, songId);
        } catch (Exception e) {
            return Result.error("移除歌曲失败：" + e.getMessage());
        }
    }

    @GetMapping("/{playlistId}/songs")
    public Result<List<SongDTO>> getPlaylistSongs(
            @PathVariable Long playlistId) {
        try {
            return playlistService.getPlaylistSongs(playlistId);
        } catch (Exception e) {
            return Result.error("获取歌单歌曲失败：" + e.getMessage());
        }
    }

    @PostMapping("/collect/{playlistId}")
    public Result<Boolean> toggleCollectPlaylist(
            @PathVariable Long playlistId,
            @AuthenticationPrincipal User user) {
        try {
            Long userId = user != null ? user.getId() : null;
            return playlistService.toggleCollectPlaylist(userId, playlistId);
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}
