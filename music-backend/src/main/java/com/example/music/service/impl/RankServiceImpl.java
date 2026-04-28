package com.example.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.music.common.Result;
import com.example.music.dto.RankListDTO;
import com.example.music.dto.RankSongDTO;
import com.example.music.entity.*;
import com.example.music.mapper.*;
import com.example.music.service.RankService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RankServiceImpl extends ServiceImpl<RankListMapper, RankList> implements RankService {

    @Autowired
    private RankListSongMapper rankListSongMapper;

    @Autowired
    private SongMapper songMapper;

    @Autowired
    private UserLikeMapper userLikeMapper;

    @Override
    public Result<List<RankListDTO>> getAllRankLists() {
        LambdaQueryWrapper<RankList> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(RankList::getId);
        List<RankList> rankLists = this.list(wrapper);
        
        List<RankListDTO> dtoList = rankLists.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return Result.success(dtoList);
    }

    @Override
    public Result<RankListDTO> getRankListByType(String type) {
        LambdaQueryWrapper<RankList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RankList::getType, type);
        RankList rankList = this.getOne(wrapper);
        
        if (rankList == null) {
            return Result.error("排行榜不存在");
        }
        
        return getRankListDetails(rankList, null);
    }

    @Override
    public Result<RankListDTO> getRankListById(Long rankListId) {
        RankList rankList = this.getById(rankListId);
        
        if (rankList == null) {
            return Result.error("排行榜不存在");
        }
        
        return getRankListDetails(rankList, null);
    }

    private Result<RankListDTO> getRankListDetails(RankList rankList, Long userId) {
        RankListDTO dto = convertToDTO(rankList);
        
        LambdaQueryWrapper<RankListSong> songWrapper = new LambdaQueryWrapper<>();
        songWrapper.eq(RankListSong::getRankListId, rankList.getId())
                .orderByAsc(RankListSong::getRankNum);
        List<RankListSong> rankListSongs = rankListSongMapper.selectList(songWrapper);
        
        if (!rankListSongs.isEmpty()) {
            List<Long> songIds = rankListSongs.stream()
                    .map(RankListSong::getSongId)
                    .collect(Collectors.toList());
            
            List<Song> songs = songMapper.selectBatchIds(songIds);
            
            List<RankSongDTO> songDTOList = new ArrayList<>();
            for (RankListSong rankSong : rankListSongs) {
                for (Song song : songs) {
                    if (song.getId().equals(rankSong.getSongId())) {
                        RankSongDTO songDTO = new RankSongDTO();
                        BeanUtils.copyProperties(song, songDTO);
                        songDTO.setRankNum(rankSong.getRankNum());
                        songDTO.setScore(rankSong.getScore());
                        
                        if (userId != null) {
                            LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
                            likeWrapper.eq(UserLike::getUserId, userId)
                                    .eq(UserLike::getSongId, song.getId());
                            UserLike userLike = userLikeMapper.selectOne(likeWrapper);
                            songDTO.setIsLiked(userLike != null);
                        } else {
                            songDTO.setIsLiked(false);
                        }
                        
                        songDTOList.add(songDTO);
                        break;
                    }
                }
            }
            
            dto.setSongs(songDTOList);
        } else {
            dto.setSongs(new ArrayList<>());
        }
        
        return Result.success(dto);
    }

    private RankListDTO convertToDTO(RankList rankList) {
        RankListDTO dto = new RankListDTO();
        BeanUtils.copyProperties(rankList, dto);
        dto.setUpdateTime(rankList.getUpdateTime() != null ? rankList.getUpdateTime().toString() : null);
        return dto;
    }
}
