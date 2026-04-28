package com.example.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.music.common.Result;
import com.example.music.dto.PlaylistDTO;
import com.example.music.dto.SongDTO;
import com.example.music.entity.*;
import com.example.music.mapper.*;
import com.example.music.service.PlaylistService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlaylistServiceImpl extends ServiceImpl<PlaylistMapper, Playlist> implements PlaylistService {

    @Autowired
    private PlaylistSongMapper playlistSongMapper;

    @Autowired
    private SongMapper songMapper;

    @Autowired
    private UserLikeMapper userLikeMapper;

    @Autowired
    private UserCollectPlaylistMapper userCollectPlaylistMapper;

    @Override
    public Result<Page<PlaylistDTO>> getPlaylistsByPage(Integer page, Integer size, String keyword, Integer type) {
        Page<Playlist> playlistPage = new Page<>(page, size);
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Playlist::getTitle, keyword)
                    .or().like(Playlist::getDescription, keyword);
        }
        
        if (type != null) {
            wrapper.eq(Playlist::getType, type);
        }
        
        wrapper.eq(Playlist::getIsPublic, 1)
                .orderByDesc(Playlist::getPlayCount, Playlist::getCollectCount);
        this.page(playlistPage, wrapper);
        
        Page<PlaylistDTO> dtoPage = new Page<>();
        dtoPage.setCurrent(playlistPage.getCurrent());
        dtoPage.setSize(playlistPage.getSize());
        dtoPage.setTotal(playlistPage.getTotal());
        dtoPage.setPages(playlistPage.getPages());
        
        List<PlaylistDTO> dtoList = playlistPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        dtoPage.setRecords(dtoList);
        
        return Result.success(dtoPage);
    }

    @Override
    public Result<PlaylistDTO> getPlaylistById(Long playlistId, Long userId) {
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        PlaylistDTO dto = convertToDTO(playlist);
        
        LambdaQueryWrapper<PlaylistSong> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(PlaylistSong::getPlaylistId, playlistId)
                .orderByAsc(PlaylistSong::getOrderNum, PlaylistSong::getCreateTime);
        List<PlaylistSong> playlistSongs = playlistSongMapper.selectList(songWrapper);
        
        dto.setSongCount(playlistSongs.size());
        
        if (!playlistSongs.isEmpty()) {
            List<Long> songIds = playlistSongs.stream()
                    .map(PlaylistSong::getSongId)
                    .collect(Collectors.toList());
            
            List<Song> songs = songMapper.selectBatchIds(songIds);
            
            List<SongDTO> songDTOList = songs.stream()
                    .map(song -> {
                        SongDTO songDTO = new SongDTO();
                        BeanUtils.copyProperties(song, songDTO);
                        
                        if (userId != null) {
                            LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
                            likeWrapper.eq(UserLike::getUserId, userId)
                                    .eq(UserLike::getSongId, song.getId());
                            UserLike userLike = userLikeMapper.selectOne(likeWrapper);
                            songDTO.setIsLiked(userLike != null);
                        } else {
                            songDTO.setIsLiked(false);
                        }
                        
                        return songDTO;
                    })
                    .collect(Collectors.toList());
            
            dto.setSongs(songDTOList);
        } else {
            dto.setSongs(new ArrayList<>());
        }
        
        if (userId != null) {
            LambdaQueryWrapper<UserCollectPlaylist> collectWrapper = new LambdaQueryWrapper<>();
            collectWrapper.eq(UserCollectPlaylist::getUserId, userId)
                    .eq(UserCollectPlaylist::getPlaylistId, playlistId);
            UserCollectPlaylist collect = userCollectPlaylistMapper.selectOne(collectWrapper);
            dto.setIsCollected(collect != null);
        } else {
            dto.setIsCollected(false);
        }
        
        LambdaUpdateWrapper<Playlist> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Playlist::getId, playlistId)
                .setSql("play_count = play_count + 1");
        this.update(updateWrapper);
        
        return Result.success(dto);
    }

    @Override
    public Result<List<PlaylistDTO>> getRecommendPlaylists(Integer limit) {
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Playlist::getType, 1)
                .eq(Playlist::getIsPublic, 1)
                .orderByDesc(Playlist::getPlayCount, Playlist::getCollectCount)
                .last("LIMIT " + limit);
        List<Playlist> playlists = this.list(wrapper);
        
        List<PlaylistDTO> dtoList = playlists.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<PlaylistDTO>> getHotPlaylists(Integer limit) {
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Playlist::getIsPublic, 1)
                .orderByDesc(Playlist::getPlayCount, Playlist::getCollectCount)
                .last("LIMIT " + limit);
        List<Playlist> playlists = this.list(wrapper);
        
        List<PlaylistDTO> dtoList = playlists.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<PlaylistDTO>> getUserPlaylists(Long userId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        LambdaQueryWrapper<Playlist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Playlist::getUserId, userId)
                .orderByDesc(Playlist::getCreateTime);
        List<Playlist> playlists = this.list(wrapper);
        
        List<PlaylistDTO> dtoList = playlists.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<List<PlaylistDTO>> getUserCollectPlaylists(Long userId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        LambdaQueryWrapper<UserCollectPlaylist> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(UserCollectPlaylist::getUserId, userId)
                .orderByDesc(UserCollectPlaylist::getCreateTime);
        List<UserCollectPlaylist> collects = userCollectPlaylistMapper.selectList(collectWrapper);
        
        if (collects.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        List<Long> playlistIds = collects.stream()
                .map(UserCollectPlaylist::getPlaylistId)
                .collect(Collectors.toList());
        
        List<Playlist> playlists = this.listByIds(playlistIds);
        
        List<PlaylistDTO> dtoList = playlists.stream()
                .map(playlist -> {
                    PlaylistDTO dto = convertToDTO(playlist);
                    dto.setIsCollected(true);
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<PlaylistDTO> createPlaylist(Long userId, String title, String description) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        if (!StringUtils.hasText(title)) {
            return Result.error("歌单名称不能为空");
        }
        
        Playlist playlist = new Playlist();
        playlist.setUserId(userId);
        playlist.setTitle(title);
        playlist.setDescription(description);
        playlist.setType(0);
        playlist.setIsPublic(1);
        playlist.setPlayCount(0);
        playlist.setCollectCount(0);
        playlist.setCreateTime(LocalDateTime.now());
        playlist.setUpdateTime(LocalDateTime.now());
        
        this.save(playlist);
        
        PlaylistDTO dto = convertToDTO(playlist);
        dto.setSongs(new ArrayList<>());
        dto.setSongCount(0);
        dto.setIsCollected(false);
        
        return Result.success(dto);
    }

    @Override
    public Result<String> updatePlaylist(Long userId, Long playlistId, String title, String description, String cover) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        if (!playlist.getUserId().equals(userId)) {
            return Result.error(403, "无权修改该歌单");
        }
        
        LambdaUpdateWrapper<Playlist> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Playlist::getId, playlistId);
        
        if (StringUtils.hasText(title)) {
            updateWrapper.set(Playlist::getTitle, title);
        }
        
        if (description != null) {
            updateWrapper.set(Playlist::getDescription, description);
        }
        
        if (StringUtils.hasText(cover)) {
            updateWrapper.set(Playlist::getCover, cover);
        }
        
        updateWrapper.set(Playlist::getUpdateTime, LocalDateTime.now());
        this.update(updateWrapper);
        
        return Result.success("歌单更新成功");
    }

    @Override
    public Result<String> deletePlaylist(Long userId, Long playlistId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        if (!playlist.getUserId().equals(userId)) {
            return Result.error(403, "无权删除该歌单");
        }
        
        LambdaQueryWrapper<PlaylistSong> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(PlaylistSong::getPlaylistId, playlistId);
        playlistSongMapper.delete(songWrapper);
        
        LambdaQueryWrapper<UserCollectPlaylist> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(UserCollectPlaylist::getPlaylistId, playlistId);
        userCollectPlaylistMapper.delete(collectWrapper);
        
        this.removeById(playlistId);
        
        return Result.success("歌单删除成功");
    }

    @Override
    public Result<String> addSongToPlaylist(Long userId, Long playlistId, Long songId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        if (!playlist.getUserId().equals(userId)) {
            return Result.error(403, "无权修改该歌单");
        }
        
        Song song = songMapper.selectById(songId);
        if (song == null) {
            return Result.error("歌曲不存在");
        }
        
        LambdaQueryWrapper<PlaylistSong> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId);
        PlaylistSong exist = playlistSongMapper.selectOne(wrapper);
        
        if (exist != null) {
            return Result.error("歌曲已在歌单中");
        }
        
        LambdaQueryWrapper<PlaylistSong> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(PlaylistSong::getPlaylistId, playlistId);
        Long count = playlistSongMapper.selectCount(countWrapper);
        
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylistId(playlistId);
        playlistSong.setSongId(songId);
        playlistSong.setOrderNum(count.intValue() + 1);
        playlistSong.setCreateTime(LocalDateTime.now());
        
        playlistSongMapper.insert(playlistSong);
        
        return Result.success("添加成功");
    }

    @Override
    public Result<String> removeSongFromPlaylist(Long userId, Long playlistId, Long songId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        if (!playlist.getUserId().equals(userId)) {
            return Result.error(403, "无权修改该歌单");
        }
        
        LambdaQueryWrapper<PlaylistSong> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlaylistSong::getPlaylistId, playlistId)
                .eq(PlaylistSong::getSongId, songId);
        int deleted = playlistSongMapper.delete(wrapper);
        
        if (deleted == 0) {
            return Result.error("歌曲不在歌单中");
        }
        
        return Result.success("移除成功");
    }

    @Override
    public Result<List<SongDTO>> getPlaylistSongs(Long playlistId) {
        LambdaQueryWrapper<PlaylistSong> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(PlaylistSong::getPlaylistId, playlistId)
                .orderByAsc(PlaylistSong::getOrderNum, PlaylistSong::getCreateTime);
        List<PlaylistSong> playlistSongs = playlistSongMapper.selectList(songWrapper);
        
        if (playlistSongs.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        List<Long> songIds = playlistSongs.stream()
                .map(PlaylistSong::getSongId)
                .collect(Collectors.toList());
        
        List<Song> songs = songMapper.selectBatchIds(songIds);
        
        List<SongDTO> dtoList = songs.stream()
                .map(song -> {
                    SongDTO dto = new SongDTO();
                    BeanUtils.copyProperties(song, dto);
                    dto.setIsLiked(false);
                    return dto;
                })
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<Boolean> toggleCollectPlaylist(Long userId, Long playlistId) {
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Playlist playlist = this.getById(playlistId);
        if (playlist == null) {
            return Result.error("歌单不存在");
        }
        
        LambdaQueryWrapper<UserCollectPlaylist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectPlaylist::getUserId, userId)
                .eq(UserCollectPlaylist::getPlaylistId, playlistId);
        UserCollectPlaylist collect = userCollectPlaylistMapper.selectOne(wrapper);
        
        if (collect != null) {
            userCollectPlaylistMapper.deleteById(collect.getId());
            
            LambdaUpdateWrapper<Playlist> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Playlist::getId, playlistId)
                    .setSql("collect_count = collect_count - 1");
            this.update(updateWrapper);
            
            return Result.success(false);
        } else {
            UserCollectPlaylist newCollect = new UserCollectPlaylist();
            newCollect.setUserId(userId);
            newCollect.setPlaylistId(playlistId);
            newCollect.setCreateTime(LocalDateTime.now());
            userCollectPlaylistMapper.insert(newCollect);
            
            LambdaUpdateWrapper<Playlist> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Playlist::getId, playlistId)
                    .setSql("collect_count = collect_count + 1");
            this.update(updateWrapper);
            
            return Result.success(true);
        }
    }

    private PlaylistDTO convertToDTO(Playlist playlist) {
        PlaylistDTO dto = new PlaylistDTO();
        BeanUtils.copyProperties(playlist, dto);
        dto.setCreateTime(playlist.getCreateTime() != null ? playlist.getCreateTime().toString() : null);
        return dto;
    }
}
