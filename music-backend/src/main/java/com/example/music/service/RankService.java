package com.example.music.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.music.common.Result;
import com.example.music.dto.RankListDTO;
import com.example.music.entity.RankList;

import java.util.List;

public interface RankService extends IService<RankList> {
    Result<List<RankListDTO>> getAllRankLists();
    Result<RankListDTO> getRankListByType(String type);
    Result<RankListDTO> getRankListById(Long rankListId);
}
