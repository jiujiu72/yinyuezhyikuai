package com.example.music.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.music.common.Result;
import com.example.music.dto.PlaylistDTO;
import com.example.music.dto.SongDTO;
import com.example.music.entity.Playlist;

import java.util.List;

public interface PlaylistService extends IService<Playlist> {
    Result<Page<PlaylistDTO>> getPlaylistsByPage(Integer page, Integer size, String keyword, Integer type);
    Result<PlaylistDTO> getPlaylistById(Long playlistId, Long userId);
    Result<List<PlaylistDTO>> getRecommendPlaylists(Integer limit);
    Result<List<PlaylistDTO>> getHotPlaylists(Integer limit);
    Result<List<PlaylistDTO>> getUserPlaylists(Long userId);
    Result<List<PlaylistDTO>> getUserCollectPlaylists(Long userId);
    Result<PlaylistDTO> createPlaylist(Long userId, String title, String description);
    Result<String> updatePlaylist(Long userId, Long playlistId, String title, String description, String cover);
    Result<String> deletePlaylist(Long userId, Long playlistId);
    Result<String> addSongToPlaylist(Long userId, Long playlistId, Long songId);
    Result<String> removeSongFromPlaylist(Long userId, Long playlistId, Long songId);
    Result<List<SongDTO>> getPlaylistSongs(Long playlistId);
    Result<Boolean> toggleCollectPlaylist(Long userId, Long playlistId);
}
