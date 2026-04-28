package com.example.music.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.music.common.Result;
import com.example.music.config.JwtUtil;
import com.example.music.dto.*;
import com.example.music.entity.*;
import com.example.music.mapper.*;
import com.example.music.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserLikeMapper userLikeMapper;

    @Autowired
    private PlayHistoryMapper playHistoryMapper;

    @Autowired
    private UserCollectPlaylistMapper userCollectPlaylistMapper;

    @Value("${file.upload.path:uploads/}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:/api/files/}")
    private String urlPrefix;

    @Override
    public Result<Map<String, Object>> login(LoginDTO loginDTO) {
        if (!StringUtils.hasText(loginDTO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (!StringUtils.hasText(loginDTO.getPassword())) {
            return Result.error("密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("userId", user.getId());
        data.put("role", user.getRole());

        return Result.success(data);
    }

    @Override
    public Result<String> register(RegisterDTO registerDTO) {
        if (!StringUtils.hasText(registerDTO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (registerDTO.getUsername().length() < 2 || registerDTO.getUsername().length() > 20) {
            return Result.error("用户名长度应为2-20个字符");
        }
        if (!StringUtils.hasText(registerDTO.getPassword())) {
            return Result.error("密码不能为空");
        }
        if (registerDTO.getPassword().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            return Result.error("两次密码输入不一致");
        }
        if (!StringUtils.hasText(registerDTO.getEmail())) {
            return Result.error("邮箱不能为空");
        }
        if (!registerDTO.getEmail().matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
            return Result.error("邮箱格式不正确");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        User existUser = this.getOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        wrapper.clear();
        wrapper.eq(User::getEmail, registerDTO.getEmail());
        existUser = this.getOne(wrapper);
        if (existUser != null) {
            return Result.error("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setNickname(registerDTO.getUsername());
        user.setLevel(1);
        user.setExperience(0);
        user.setFollowerCount(0);
        user.setFollowingCount(0);
        user.setPlayCount(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        this.save(user);
        return Result.success("注册成功");
    }

    @Override
    public Result<UserInfoDTO> getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        UserInfoDTO userInfoDTO = new UserInfoDTO();
        BeanUtils.copyProperties(user, userInfoDTO);

        return Result.success(userInfoDTO);
    }

    @Override
    public Result<UserInfoDTO> updateUserInfo(Long userId, UpdateUserInfoDTO updateUserInfoDTO) {
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId);

        if (StringUtils.hasText(updateUserInfoDTO.getNickname())) {
            if (updateUserInfoDTO.getNickname().length() > 50) {
                return Result.error("昵称长度不能超过50个字符");
            }
            updateWrapper.set(User::getNickname, updateUserInfoDTO.getNickname());
        }

        if (StringUtils.hasText(updateUserInfoDTO.getSignature())) {
            if (updateUserInfoDTO.getSignature().length() > 200) {
                return Result.error("个性签名长度不能超过200个字符");
            }
            updateWrapper.set(User::getSignature, updateUserInfoDTO.getSignature());
        }

        if (StringUtils.hasText(updateUserInfoDTO.getEmail())) {
            if (!updateUserInfoDTO.getEmail().matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                return Result.error("邮箱格式不正确");
            }
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getEmail, updateUserInfoDTO.getEmail())
                    .ne(User::getId, userId);
            User existUser = this.getOne(queryWrapper);
            if (existUser != null) {
                return Result.error("邮箱已被使用");
            }
            updateWrapper.set(User::getEmail, updateUserInfoDTO.getEmail());
        }

        if (StringUtils.hasText(updateUserInfoDTO.getPhone())) {
            if (!updateUserInfoDTO.getPhone().matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getPhone, updateUserInfoDTO.getPhone())
                    .ne(User::getId, userId);
            User existUser = this.getOne(queryWrapper);
            if (existUser != null) {
                return Result.error("手机号已被使用");
            }
            updateWrapper.set(User::getPhone, updateUserInfoDTO.getPhone());
        }

        if (StringUtils.hasText(updateUserInfoDTO.getAvatar())) {
            updateWrapper.set(User::getAvatar, updateUserInfoDTO.getAvatar());
        }

        updateWrapper.set(User::getUpdateTime, LocalDateTime.now());
        this.update(updateWrapper);

        User updatedUser = this.getById(userId);
        UserInfoDTO userInfoDTO = new UserInfoDTO();
        BeanUtils.copyProperties(updatedUser, userInfoDTO);

        return Result.success(userInfoDTO);
    }

    @Override
    public Result<String> updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO) {
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!StringUtils.hasText(updatePasswordDTO.getOldPassword())) {
            return Result.error("原密码不能为空");
        }
        if (!StringUtils.hasText(updatePasswordDTO.getNewPassword())) {
            return Result.error("新密码不能为空");
        }
        if (updatePasswordDTO.getNewPassword().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        if (!updatePasswordDTO.getNewPassword().equals(updatePasswordDTO.getConfirmPassword())) {
            return Result.error("两次新密码输入不一致");
        }

        if (!passwordEncoder.matches(updatePasswordDTO.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .set(User::getPassword, passwordEncoder.encode(updatePasswordDTO.getNewPassword()))
                .set(User::getUpdateTime, LocalDateTime.now());
        this.update(updateWrapper);

        return Result.success("密码修改成功");
    }

    @Override
    public Result<String> uploadAvatar(Long userId, MultipartFile file) {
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

        try {
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String saveDir = uploadPath + "avatar/" + datePath + "/";
            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            String savePath = saveDir + fileName;

            file.transferTo(new File(savePath));

            String avatarUrl = urlPrefix + "avatar/" + datePath + "/" + fileName;

            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .set(User::getAvatar, avatarUrl)
                    .set(User::getUpdateTime, LocalDateTime.now());
            this.update(updateWrapper);

            return Result.success(avatarUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getUserStats(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LambdaQueryWrapper<UserLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(UserLike::getUserId, userId);
        Long likeCount = userLikeMapper.selectCount(likeWrapper);

        LambdaQueryWrapper<PlayHistory> historyWrapper = new LambdaQueryWrapper<>();
        historyWrapper.eq(PlayHistory::getUserId, userId);
        Long historyCount = playHistoryMapper.selectCount(historyWrapper);

        LambdaQueryWrapper<UserCollectPlaylist> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(UserCollectPlaylist::getUserId, userId);
        Long collectCount = userCollectPlaylistMapper.selectCount(collectWrapper);

        Map<String, Object> stats = new HashMap<>();
        stats.put("likeCount", likeCount);
        stats.put("historyCount", historyCount);
        stats.put("collectCount", collectCount);
        stats.put("level", user.getLevel());
        stats.put("experience", user.getExperience());
        stats.put("followerCount", user.getFollowerCount());
        stats.put("followingCount", user.getFollowingCount());
        stats.put("playCount", user.getPlayCount());

        return Result.success(stats);
    }
}
