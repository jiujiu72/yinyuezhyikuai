package com.example.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.music.common.Result;
import com.example.music.dto.ReviewSongDTO;
import com.example.music.dto.SongDTO;
import com.example.music.entity.Song;
import com.example.music.mapper.SongMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/song")
public class AdminSongController {

    @Autowired
    private SongMapper songMapper;

    @Value("${file.upload.path:uploads/}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:/api/files/}")
    private String urlPrefix;

    @GetMapping("/list")
    public Result<Page<SongDTO>> getSongList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        try {
            Page<Song> songPage = new Page<>(page, size);
            LambdaQueryWrapper<Song> wrapper = new LambdaQueryWrapper<>();
            
            if (StringUtils.hasText(keyword)) {
                wrapper.like(Song::getTitle, keyword)
                        .or().like(Song::getArtist, keyword)
                        .or().like(Song::getAlbum, keyword);
            }
            
            if (status != null) {
                wrapper.eq(Song::getStatus, status);
            }
            
            wrapper.orderByDesc(Song::getCreateTime);
            songPage = songMapper.selectPage(songPage, wrapper);
            
            Page<SongDTO> dtoPage = new Page<>();
            dtoPage.setCurrent(songPage.getCurrent());
            dtoPage.setSize(songPage.getSize());
            dtoPage.setTotal(songPage.getTotal());
            dtoPage.setPages(songPage.getPages());
            
            dtoPage.setRecords(songPage.getRecords().stream()
                    .map(this::convertToDTO)
                    .toList());
            
            return Result.success(dtoPage);
        } catch (Exception e) {
            return Result.error("获取歌曲列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{songId}")
    public Result<SongDTO> getSongById(@PathVariable Long songId) {
        try {
            Song song = songMapper.selectById(songId);
            if (song == null) {
                return Result.error("歌曲不存在");
            }
            return Result.success(convertToDTO(song));
        } catch (Exception e) {
            return Result.error("获取歌曲详情失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload")
    public Result<String> uploadSongFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.error("文件名无效");
            }

            String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            if (!extension.matches("mp3|wav|flac|m4a|ogg")) {
                return Result.error("仅支持mp3、wav、flac、m4a、ogg格式的音频文件");
            }

            long maxSize = 50 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return Result.error("文件大小不能超过50MB");
            }

            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String saveDir = uploadPath + "song/" + datePath + "/";
            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            String savePath = saveDir + fileName;

            file.transferTo(new File(savePath));

            String songUrl = urlPrefix + "song/" + datePath + "/" + fileName;

            return Result.success(songUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/cover/upload")
    public Result<String> uploadSongCover(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return Result.error("文件名无效");
            }

            String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            if (!extension.matches("jpg|jpeg|png|gif|bmp|webp")) {
                return Result.error("仅支持jpg、jpeg、png、gif、bmp、webp格式的图片");
            }

            long maxSize = 5 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return Result.error("文件大小不能超过5MB");
            }

            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String saveDir = uploadPath + "song/cover/" + datePath + "/";
            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            String savePath = saveDir + fileName;

            file.transferTo(new File(savePath));

            String coverUrl = urlPrefix + "song/cover/" + datePath + "/" + fileName;

            return Result.success(coverUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<String> addSong(@RequestBody SongDTO songDTO) {
        try {
            if (!StringUtils.hasText(songDTO.getTitle())) {
                return Result.error("歌曲名称不能为空");
            }
            if (!StringUtils.hasText(songDTO.getArtist())) {
                return Result.error("歌手名称不能为空");
            }

            Song song = new Song();
            song.setTitle(songDTO.getTitle());
            song.setArtist(songDTO.getArtist());
            song.setAlbum(songDTO.getAlbum());
            song.setCover(songDTO.getCover());
            song.setUrl(songDTO.getUrl());
            song.setLyrics(songDTO.getLyrics());
            song.setDuration(songDTO.getDuration() != null ? songDTO.getDuration() : 0);
            song.setPlayCount(0);
            song.setLikeCount(0);
            song.setStatus(songDTO.getStatus() != null ? songDTO.getStatus() : 1);
            song.setCreateTime(LocalDateTime.now());
            song.setUpdateTime(LocalDateTime.now());

            songMapper.insert(song);
            return Result.success("歌曲添加成功");
        } catch (Exception e) {
            return Result.error("添加歌曲失败：" + e.getMessage());
        }
    }

    @PutMapping("/update/{songId}")
    public Result<String> updateSong(@PathVariable Long songId, @RequestBody SongDTO songDTO) {
        try {
            Song song = songMapper.selectById(songId);
            if (song == null) {
                return Result.error("歌曲不存在");
            }

            LambdaUpdateWrapper<Song> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Song::getId, songId);

            if (StringUtils.hasText(songDTO.getTitle())) {
                updateWrapper.set(Song::getTitle, songDTO.getTitle());
            }
            if (StringUtils.hasText(songDTO.getArtist())) {
                updateWrapper.set(Song::getArtist, songDTO.getArtist());
            }
            if (songDTO.getAlbum() != null) {
                updateWrapper.set(Song::getAlbum, songDTO.getAlbum());
            }
            if (songDTO.getCover() != null) {
                updateWrapper.set(Song::getCover, songDTO.getCover());
            }
            if (songDTO.getUrl() != null) {
                updateWrapper.set(Song::getUrl, songDTO.getUrl());
            }
            if (songDTO.getLyrics() != null) {
                updateWrapper.set(Song::getLyrics, songDTO.getLyrics());
            }
            if (songDTO.getDuration() != null) {
                updateWrapper.set(Song::getDuration, songDTO.getDuration());
            }
            if (songDTO.getStatus() != null) {
                updateWrapper.set(Song::getStatus, songDTO.getStatus());
            }

            updateWrapper.set(Song::getUpdateTime, LocalDateTime.now());
            songMapper.update(null, updateWrapper);

            return Result.success("歌曲信息更新成功");
        } catch (Exception e) {
            return Result.error("更新歌曲信息失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{songId}")
    public Result<String> deleteSong(@PathVariable Long songId) {
        try {
            Song song = songMapper.selectById(songId);
            if (song == null) {
                return Result.error("歌曲不存在");
            }

            songMapper.deleteById(songId);
            return Result.success("歌曲删除成功");
        } catch (Exception e) {
            return Result.error("删除歌曲失败：" + e.getMessage());
        }
    }

    @PutMapping("/review")
    public Result<String> reviewSong(@RequestBody ReviewSongDTO reviewSongDTO) {
        try {
            if (reviewSongDTO.getSongId() == null) {
                return Result.error("歌曲ID不能为空");
            }
            if (reviewSongDTO.getStatus() == null || (reviewSongDTO.getStatus() != 0 && reviewSongDTO.getStatus() != 1 && reviewSongDTO.getStatus() != 2)) {
                return Result.error("审核状态无效，只能是0(待审核)、1(已通过)、2(已拒绝)");
            }

            Song song = songMapper.selectById(reviewSongDTO.getSongId());
            if (song == null) {
                return Result.error("歌曲不存在");
            }

            LambdaUpdateWrapper<Song> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Song::getId, reviewSongDTO.getSongId())
                    .set(Song::getStatus, reviewSongDTO.getStatus())
                    .set(Song::getUpdateTime, LocalDateTime.now());
            songMapper.update(null, updateWrapper);

            String statusText = switch (reviewSongDTO.getStatus()) {
                case 0 -> "待审核";
                case 1 -> "已通过";
                case 2 -> "已拒绝";
                default -> "未知";
            };

            return Result.success("歌曲审核状态已更新为：" + statusText);
        } catch (Exception e) {
            return Result.error("审核歌曲失败：" + e.getMessage());
        }
    }

    private SongDTO convertToDTO(Song song) {
        SongDTO dto = new SongDTO();
        BeanUtils.copyProperties(song, dto);
        return dto;
    }
}
