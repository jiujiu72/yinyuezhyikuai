package com.example.music.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.music.common.Result;
import com.example.music.dto.SongDTO;
import com.example.music.entity.Song;

import java.util.List;

public interface SongService extends IService<Song> {
    Result<Page<SongDTO>> getSongsByPage(Integer page, Integer size, String keyword);
    Result<SongDTO> getSongById(Long songId, Long userId);
    Result<List<SongDTO>> getRecommendSongs(Long userId, Integer limit);
    Result<List<SongDTO>> getDailyRecommendSongs(Long userId);
    Result<List<SongDTO>> getHotSongs(Integer limit);
    Result<List<SongDTO>> getNewSongs(Integer limit);
    Result<Boolean> toggleLike(Long userId, Long songId);
    Result<List<SongDTO>> getUserLikedSongs(Long userId);
    Result<Boolean> addPlayHistory(Long userId, Long songId);
    Result<List<SongDTO>> getUserPlayHistory(Long userId, Integer limit);
}
