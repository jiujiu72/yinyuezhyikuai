package com.example.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.music.common.Result;
import com.example.music.dto.RankListDTO;
import com.example.music.dto.RankSongDTO;
import com.example.music.dto.UpdateRankSongDTO;
import com.example.music.entity.RankList;
import com.example.music.entity.RankListSong;
import com.example.music.entity.Song;
import com.example.music.mapper.RankListMapper;
import com.example.music.mapper.RankListSongMapper;
import com.example.music.mapper.SongMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/rank")
public class AdminRankController {

    @Autowired
    private RankListMapper rankListMapper;

    @Autowired
    private RankListSongMapper rankListSongMapper;

    @Autowired
    private SongMapper songMapper;

    @GetMapping("/list")
    public Result<List<RankListDTO>> getAllRankLists() {
        try {
            LambdaQueryWrapper<RankList> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByAsc(RankList::getId);
            List<RankList> rankLists = rankListMapper.selectList(wrapper);

            List<RankListDTO> dtoList = rankLists.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            return Result.success(dtoList);
        } catch (Exception e) {
            return Result.error("获取排行榜列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{rankListId}")
    public Result<RankListDTO> getRankListById(@PathVariable Long rankListId) {
        try {
            RankList rankList = rankListMapper.selectById(rankListId);
            if (rankList == null) {
                return Result.error("排行榜不存在");
            }

            return getRankListDetails(rankList);
        } catch (Exception e) {
            return Result.error("获取排行榜详情失败：" + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<String> addRankList(@RequestBody RankListDTO rankListDTO) {
        try {
            if (!StringUtils.hasText(rankListDTO.getTitle())) {
                return Result.error("排行榜名称不能为空");
            }
            if (!StringUtils.hasText(rankListDTO.getType())) {
                return Result.error("排行榜类型不能为空");
            }

            LambdaQueryWrapper<RankList> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RankList::getType, rankListDTO.getType());
            RankList existRankList = rankListMapper.selectOne(wrapper);
            if (existRankList != null) {
                return Result.error("排行榜类型已存在");
            }

            RankList rankList = new RankList();
            rankList.setTitle(rankListDTO.getTitle());
            rankList.setCover(rankListDTO.getCover());
            rankList.setType(rankListDTO.getType());
            rankList.setDescription(rankListDTO.getDescription());
            rankList.setCreateTime(LocalDateTime.now());
            rankList.setUpdateTime(LocalDateTime.now());

            rankListMapper.insert(rankList);
            return Result.success("排行榜创建成功");
        } catch (Exception e) {
            return Result.error("创建排行榜失败：" + e.getMessage());
        }
    }

    @PutMapping("/update/{rankListId}")
    public Result<String> updateRankList(@PathVariable Long rankListId, @RequestBody RankListDTO rankListDTO) {
        try {
            RankList rankList = rankListMapper.selectById(rankListId);
            if (rankList == null) {
                return Result.error("排行榜不存在");
            }

            LambdaUpdateWrapper<RankList> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RankList::getId, rankListId);

            if (StringUtils.hasText(rankListDTO.getTitle())) {
                updateWrapper.set(RankList::getTitle, rankListDTO.getTitle());
            }
            if (rankListDTO.getCover() != null) {
                updateWrapper.set(RankList::getCover, rankListDTO.getCover());
            }
            if (StringUtils.hasText(rankListDTO.getType())) {
                LambdaQueryWrapper<RankList> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(RankList::getType, rankListDTO.getType())
                        .ne(RankList::getId, rankListId);
                RankList existRankList = rankListMapper.selectOne(queryWrapper);
                if (existRankList != null) {
                    return Result.error("排行榜类型已存在");
                }
                updateWrapper.set(RankList::getType, rankListDTO.getType());
            }
            if (rankListDTO.getDescription() != null) {
                updateWrapper.set(RankList::getDescription, rankListDTO.getDescription());
            }

            updateWrapper.set(RankList::getUpdateTime, LocalDateTime.now());
            rankListMapper.update(null, updateWrapper);

            return Result.success("排行榜信息更新成功");
        } catch (Exception e) {
            return Result.error("更新排行榜信息失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{rankListId}")
    public Result<String> deleteRankList(@PathVariable Long rankListId) {
        try {
            RankList rankList = rankListMapper.selectById(rankListId);
            if (rankList == null) {
                return Result.error("排行榜不存在");
            }

            LambdaQueryWrapper<RankListSong> songWrapper = new LambdaQueryWrapper<>();
            songWrapper.eq(RankListSong::getRankListId, rankListId);
            rankListSongMapper.delete(songWrapper);

            rankListMapper.deleteById(rankListId);
            return Result.success("排行榜删除成功");
        } catch (Exception e) {
            return Result.error("删除排行榜失败：" + e.getMessage());
        }
    }

    @PostMapping("/song/add")
    public Result<String> addSongToRankList(@RequestBody UpdateRankSongDTO updateRankSongDTO) {
        try {
            if (updateRankSongDTO.getRankListId() == null) {
                return Result.error("排行榜ID不能为空");
            }
            if (updateRankSongDTO.getSongId() == null) {
                return Result.error("歌曲ID不能为空");
            }
            if (updateRankSongDTO.getRankNum() == null) {
                return Result.error("排名不能为空");
            }

            RankList rankList = rankListMapper.selectById(updateRankSongDTO.getRankListId());
            if (rankList == null) {
                return Result.error("排行榜不存在");
            }

            Song song = songMapper.selectById(updateRankSongDTO.getSongId());
            if (song == null) {
                return Result.error("歌曲不存在");
            }

            LambdaQueryWrapper<RankListSong> existWrapper = new LambdaQueryWrapper<>();
            existWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                    .eq(RankListSong::getSongId, updateRankSongDTO.getSongId());
            RankListSong existRankSong = rankListSongMapper.selectOne(existWrapper);
            if (existRankSong != null) {
                return Result.error("歌曲已存在于该排行榜中");
            }

            LambdaQueryWrapper<RankListSong> rankWrapper = new LambdaQueryWrapper<>();
            rankWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                    .eq(RankListSong::getRankNum, updateRankSongDTO.getRankNum());
            RankListSong existRankNum = rankListSongMapper.selectOne(rankWrapper);
            if (existRankNum != null) {
                LambdaUpdateWrapper<RankListSong> shiftWrapper = new LambdaUpdateWrapper<>();
                shiftWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                        .ge(RankListSong::getRankNum, updateRankSongDTO.getRankNum())
                        .setSql("rank_num = rank_num + 1");
                rankListSongMapper.update(null, shiftWrapper);
            }

            RankListSong rankListSong = new RankListSong();
            rankListSong.setRankListId(updateRankSongDTO.getRankListId());
            rankListSong.setSongId(updateRankSongDTO.getSongId());
            rankListSong.setRankNum(updateRankSongDTO.getRankNum());
            rankListSong.setScore(updateRankSongDTO.getScore() != null ? updateRankSongDTO.getScore() : 0);
            rankListSong.setCreateTime(LocalDateTime.now());

            rankListSongMapper.insert(rankListSong);

            LambdaUpdateWrapper<RankList> rankUpdate = new LambdaUpdateWrapper<>();
            rankUpdate.eq(RankList::getId, updateRankSongDTO.getRankListId())
                    .set(RankList::getUpdateTime, LocalDateTime.now());
            rankListMapper.update(null, rankUpdate);

            return Result.success("歌曲已添加到排行榜");
        } catch (Exception e) {
            return Result.error("添加歌曲到排行榜失败：" + e.getMessage());
        }
    }

    @PutMapping("/song/update")
    public Result<String> updateRankSong(@RequestBody UpdateRankSongDTO updateRankSongDTO) {
        try {
            if (updateRankSongDTO.getRankListId() == null) {
                return Result.error("排行榜ID不能为空");
            }
            if (updateRankSongDTO.getSongId() == null) {
                return Result.error("歌曲ID不能为空");
            }

            LambdaQueryWrapper<RankListSong> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                    .eq(RankListSong::getSongId, updateRankSongDTO.getSongId());
            RankListSong rankListSong = rankListSongMapper.selectOne(wrapper);

            if (rankListSong == null) {
                return Result.error("歌曲不在该排行榜中");
            }

            if (updateRankSongDTO.getRankNum() != null && !updateRankSongDTO.getRankNum().equals(rankListSong.getRankNum())) {
                LambdaQueryWrapper<RankListSong> existRankWrapper = new LambdaQueryWrapper<>();
                existRankWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                        .eq(RankListSong::getRankNum, updateRankSongDTO.getRankNum());
                RankListSong existRankNum = rankListSongMapper.selectOne(existRankWrapper);
                
                if (existRankNum != null) {
                    if (updateRankSongDTO.getRankNum() < rankListSong.getRankNum()) {
                        LambdaUpdateWrapper<RankListSong> shiftWrapper = new LambdaUpdateWrapper<>();
                        shiftWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                                .ge(RankListSong::getRankNum, updateRankSongDTO.getRankNum())
                                .lt(RankListSong::getRankNum, rankListSong.getRankNum())
                                .setSql("rank_num = rank_num + 1");
                        rankListSongMapper.update(null, shiftWrapper);
                    } else {
                        LambdaUpdateWrapper<RankListSong> shiftWrapper = new LambdaUpdateWrapper<>();
                        shiftWrapper.eq(RankListSong::getRankListId, updateRankSongDTO.getRankListId())
                                .gt(RankListSong::getRankNum, rankListSong.getRankNum())
                                .le(RankListSong::getRankNum, updateRankSongDTO.getRankNum())
                                .setSql("rank_num = rank_num - 1");
                        rankListSongMapper.update(null, shiftWrapper);
                    }
                }
            }

            LambdaUpdateWrapper<RankListSong> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RankListSong::getId, rankListSong.getId());

            if (updateRankSongDTO.getRankNum() != null) {
                updateWrapper.set(RankListSong::getRankNum, updateRankSongDTO.getRankNum());
            }
            if (updateRankSongDTO.getScore() != null) {
                updateWrapper.set(RankListSong::getScore, updateRankSongDTO.getScore());
            }

            rankListSongMapper.update(null, updateWrapper);

            LambdaUpdateWrapper<RankList> rankUpdate = new LambdaUpdateWrapper<>();
            rankUpdate.eq(RankList::getId, updateRankSongDTO.getRankListId())
                    .set(RankList::getUpdateTime, LocalDateTime.now());
            rankListMapper.update(null, rankUpdate);

            return Result.success("排行榜歌曲信息更新成功");
        } catch (Exception e) {
            return Result.error("更新排行榜歌曲信息失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/song/remove")
    public Result<String> removeSongFromRankList(
            @RequestParam Long rankListId,
            @RequestParam Long songId) {
        try {
            LambdaQueryWrapper<RankListSong> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RankListSong::getRankListId, rankListId)
                    .eq(RankListSong::getSongId, songId);
            RankListSong rankListSong = rankListSongMapper.selectOne(wrapper);

            if (rankListSong == null) {
                return Result.error("歌曲不在该排行榜中");
            }

            Integer oldRankNum = rankListSong.getRankNum();
            rankListSongMapper.deleteById(rankListSong.getId());

            LambdaUpdateWrapper<RankListSong> shiftWrapper = new LambdaUpdateWrapper<>();
            shiftWrapper.eq(RankListSong::getRankListId, rankListId)
                    .gt(RankListSong::getRankNum, oldRankNum)
                    .setSql("rank_num = rank_num - 1");
            rankListSongMapper.update(null, shiftWrapper);

            LambdaUpdateWrapper<RankList> rankUpdate = new LambdaUpdateWrapper<>();
            rankUpdate.eq(RankList::getId, rankListId)
                    .set(RankList::getUpdateTime, LocalDateTime.now());
            rankListMapper.update(null, rankUpdate);

            return Result.success("歌曲已从排行榜移除");
        } catch (Exception e) {
            return Result.error("从排行榜移除歌曲失败：" + e.getMessage());
        }
    }

    @PutMapping("/refresh/{rankListId}")
    public Result<String> refreshRankList(@PathVariable Long rankListId) {
        try {
            RankList rankList = rankListMapper.selectById(rankListId);
            if (rankList == null) {
                return Result.error("排行榜不存在");
            }

            LambdaUpdateWrapper<RankList> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RankList::getId, rankListId)
                    .set(RankList::getUpdateTime, LocalDateTime.now());
            rankListMapper.update(null, updateWrapper);

            return Result.success("排行榜数据已更新");
        } catch (Exception e) {
            return Result.error("更新排行榜数据失败：" + e.getMessage());
        }
    }

    private Result<RankListDTO> getRankListDetails(RankList rankList) {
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
                        songDTO.setIsLiked(false);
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
