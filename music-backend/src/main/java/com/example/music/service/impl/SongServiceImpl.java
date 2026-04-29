package com.example.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.music.common.Result;
import com.example.music.dto.SongDTO;
import com.example.music.entity.PlayHistory;
import com.example.music.entity.Song;
import com.example.music.entity.UserLike;
import com.example.music.mapper.PlayHistoryMapper;
import com.example.music.mapper.SongMapper;
import com.example.music.mapper.UserLikeMapper;
import com.example.music.service.SongService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class SongServiceImpl extends ServiceImpl<SongMapper, Song> implements SongService {

    @Autowired
    private UserLikeMapper userLikeMapper;

    @Autowired
    private PlayHistoryMapper playHistoryMapper;

    @Override
    public Result<Page<SongDTO>> getSongsByPage(Integer page, Integer size, String keyword) {
        Page<Song> songPage = new Page<>(page, size);
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Song::getTitle, keyword)
                    .or().like(Song::getArtist, keyword)
                    .or().like(Song::getAlbum, keyword);
        }
        
        wrapper.orderByDesc(Song::getPlayCount);
        this.page(songPage, wrapper);
        
        Page<SongDTO> dtoPage = new Page<>();
        dtoPage.setCurrent(songPage.getCurrent());
        dtoPage.setSize(songPage.getSize());
        dtoPage.setTotal(songPage.getTotal());
        dtoPage.setPages(songPage.getPages());
        
        List<SongDTO> dtoList = songPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        dtoPage.setRecords(dtoList);
        
        return Result.success(dtoPage);
    }

    @Override
    public Result<SongDTO> getSongById(Long songId, Long userId) {
        Song song = this.getById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        
        SongDTO dto = convertToDTO(song);
        
        if (userId != null) {
            LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
            likeWrapper.eq(UserLike::getUserId, userId)
                    .eq(UserLike::getSongId, songId);
            UserLike userLike = userLikeMapper.selectOne(likeWrapper);
            dto.setIsLiked(userLike != null);
        } else {
            dto.setIsLiked(false);
        }
        
        return Result.success(dto);
    }

    @Override
    public Result<List<SongDTO>> getRecommendSongs(Long userId, Integer limit) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Song::getPlayCount, Song::getLikeCount)
                .last("LIMIT " + limit);
        List<Song> songs = this.list(wrapper);
        
        List<SongDTO> dtoList = songs.stream()
                .map(song -> {
                    SongDTO dto = convertToDTO(song);
                    if (userId != null) {
                        LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
                        likeWrapper.eq(UserLike::getUserId, userId)
                                .eq(UserLike::getSongId, song.getId());
                        UserLike userLike = userLikeMapper.selectOne(likeWrapper);
                        dto.setIsLiked(userLike != null);
                    } else {
                        dto.setIsLiked(false);
                    }
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<SongDTO>> getDailyRecommendSongs(Long userId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        LocalDate today = LocalDate.now();
        long seed = today.toEpochDay() * 31 + userId;
        Random random = new Random(seed);
        
        LambdaQueryWrapper<Song> countWrapper = new LambdaQueryWrapper<>();
        Long totalCount = this.count(countWrapper);
        
        if (totalCount == 0) {
            return Result.success(new ArrayList<>());
        }
        
        int recommendCount = Math.min(20, totalCount.intValue());
        
        LambdaQueryWrapper<Song> allSongsWrapper = new LambdaQueryWrapper<>();
        allSongsWrapper.orderByDesc(Song::getPlayCount);
        List<Song> allSongs = this.list(allSongsWrapper);
        
        List<Song> selectedSongs = new ArrayList<>();
        List<Integer> selectedIndices = new ArrayList<>();
        
        while (selectedSongs.size() < recommendCount && selectedIndices.size() < allSongs.size()) {
            int randomIndex = random.nextInt(allSongs.size());
            if (!selectedIndices.contains(randomIndex)) {
                selectedIndices.add(randomIndex);
                selectedSongs.add(allSongs.get(randomIndex));
            }
        }
        
        List<SongDTO> dtoList = selectedSongs.stream()
                .map(song -> {
                    SongDTO dto = convertToDTO(song);
                    LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
                    likeWrapper.eq(UserLike::getUserId, userId)
                            .eq(UserLike::getSongId, song.getId());
                    UserLike userLike = userLikeMapper.selectOne(likeWrapper);
                    dto.setIsLiked(userLike != null);
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<SongDTO>> getHotSongs(Integer limit) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Song::getPlayCount)
                .last("LIMIT " + limit);
        List<Song> songs = this.list(wrapper);
        
        List<SongDTO> dtoList = songs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<SongDTO>> getNewSongs(Integer limit) {
        LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Song::getCreateTime)
                .last("LIMIT " + limit);
        List<Song> songs = this.list(wrapper);
        
        List<SongDTO> dtoList = songs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<Boolean> toggleLike(Long userId, Long songId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Song song = this.getById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        
        LambdaQueryWrapper<UserLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLike::getUserId, userId)
                .eq(UserLike::getSongId, songId);
        UserLike userLike = userLikeMapper.selectOne(wrapper);
        
        if (userLike != null) {
            userLikeMapper.deleteById(userLike.getId());
            
            LambdaUpdateWrapper<Song> songUpdate = new LambdaUpdateWrapper<>();
            songUpdate.eq(Song::getId, songId)
                    .setSql("like_count = like_count - 1");
            this.update(songUpdate);
            
            return Result.success(false);
        } else {
            UserLike newLike = new UserLike();
            newLike.setUserId(userId);
            newLike.setSongId(songId);
            newLike.setCreateTime(LocalDateTime.now());
            userLikeMapper.insert(newLike);
            
            LambdaUpdateWrapper<Song> songUpdate = new LambdaUpdateWrapper<>();
            songUpdate.eq(Song::getId, songId)
                    .setSql("like_count = like_count + 1");
            this.update(songUpdate);
            
            return Result.success(true);
        }
    }

    @Override
    public Result<List<SongDTO>> getUserLikedSongs(Long userId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(UserLike::getUserId, userId)
                .orderByDesc(UserLike::getCreateTime);
        List<UserLike> userLikes = userLikeMapper.selectList(likeWrapper);
        
        if (userLikes.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        List<Long> songIds = userLikes.stream()
                .map(UserLike::getSongId)
                .collect(Collectors.toList());
        
        List<Song> songs = this.listByIds(songIds);
        
        List<SongDTO> dtoList = songs.stream()
                .map(song -> {
                    SongDTO dto = convertToDTO(song);
                    dto.setIsLiked(true);
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<Boolean> addPlayHistory(Long userId, Long songId) {
        if (userId == null) {
            return Result.success(true);
        }
        
        Song song = this.getById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        
        PlayHistory playHistory = new PlayHistory();
        playHistory.setUserId(userId);
        playHistory.setSongId(songId);
        playHistory.setPlayTime(LocalDateTime.now());
        playHistoryMapper.insert(playHistory);
        
        LambdaUpdateWrapper<Song> songUpdate = new LambdaUpdateWrapper<>();
        songUpdate.eq(Song::getId, songId)
                .setSql("play_count = play_count + 1");
        this.update(songUpdate);
        
        return Result.success(true);
    }

    @Override
    public Result<List<SongDTO>> getUserPlayHistory(Long userId, Integer limit) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        LambdaQueryWrapper<PlayHistory> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(PlayHistory::getUserId, userId)
                .orderByDesc(PlayHistory::getPlayTime)
                .last("LIMIT " + limit);
        List<PlayHistory> playHistories = playHistoryMapper.selectList(historyWrapper);
        
        if (playHistories.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        List<Long> songIds = playHistories.stream()
                .map(PlayHistory::getSongId)
                .distinct()
                .collect(Collectors.toList());
        
        List<Song> songs = this.listByIds(songIds);
        
        List<SongDTO> dtoList = songs.stream()
                .map(song -> {
                    SongDTO dto = convertToDTO(song);
                    
                    LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
                    likeWrapper.eq(UserLike::getUserId, userId)
                            .eq(UserLike::getSongId, song.getId());
                    UserLike userLike = userLikeMapper.selectOne(likeWrapper);
                    dto.setIsLiked(userLike != null);
                    
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    private SongDTO convertToDTO(Song song) {
        SongDTO dto = new SongDTO();
        BeanUtils.copyProperties(song, dto);
        return dto;
    }
}
