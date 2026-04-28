package com.example.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.music.common.Result;
import com.example.music.dto.AdminUserDTO;
import com.example.music.entity.User;
import com.example.music.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/list")
    public Result<Page<AdminUserDTO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role) {
        try {
            Page<User> userPage = new Page<>(page, size);
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            
            if (StringUtils.hasText(keyword)) {
                wrapper.like(User::getUsername, keyword)
                        .or().like(User::getNickname, keyword)
                        .or().like(User::getEmail, keyword);
            }
            
            if (role != null) {
                wrapper.eq(User::getRole, role);
            }
            
            wrapper.orderByDesc(User::getCreateTime);
            userPage = userMapper.selectPage(userPage, wrapper);
            
            Page<AdminUserDTO> dtoPage = new Page<>();
            dtoPage.setCurrent(userPage.getCurrent());
            dtoPage.setSize(userPage.getSize());
            dtoPage.setTotal(userPage.getTotal());
            dtoPage.setPages(userPage.getPages());
            
            List<AdminUserDTO> dtoList = new ArrayList<>();
            for (User user : userPage.getRecords()) {
                AdminUserDTO dto = new AdminUserDTO();
                BeanUtils.copyProperties(user, dto);
                dto.setPassword(null);
                dtoList.add(dto);
            }
            dtoPage.setRecords(dtoList);
            
            return Result.success(dtoPage);
        } catch (Exception e) {
            return Result.error("获取用户列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public Result<AdminUserDTO> getUserById(@PathVariable Long userId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            AdminUserDTO dto = new AdminUserDTO();
            BeanUtils.copyProperties(user, dto);
            dto.setPassword(null);
            
            return Result.success(dto);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<String> addUser(@RequestBody AdminUserDTO adminUserDTO) {
        try {
            if (!StringUtils.hasText(adminUserDTO.getUsername())) {
                return Result.error("用户名不能为空");
            }
            if (adminUserDTO.getUsername().length() < 2 || adminUserDTO.getUsername().length() > 20) {
                return Result.error("用户名长度应为2-20个字符");
            }
            if (!StringUtils.hasText(adminUserDTO.getPassword())) {
                return Result.error("密码不能为空");
            }
            if (adminUserDTO.getPassword().length() < 6) {
                return Result.error("密码长度不能少于6位");
            }
            
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUsername, adminUserDTO.getUsername());
            User existUser = userMapper.selectOne(wrapper);
            if (existUser != null) {
                return Result.error("用户名已存在");
            }
            
            if (StringUtils.hasText(adminUserDTO.getEmail())) {
                wrapper.clear();
                wrapper.eq(User::getEmail, adminUserDTO.getEmail());
                existUser = userMapper.selectOne(wrapper);
                if (existUser != null) {
                    return Result.error("邮箱已被注册");
                }
            }
            
            User user = new User();
            user.setUsername(adminUserDTO.getUsername());
            user.setPassword(passwordEncoder.encode(adminUserDTO.getPassword()));
            user.setEmail(adminUserDTO.getEmail());
            user.setPhone(adminUserDTO.getPhone());
            user.setNickname(StringUtils.hasText(adminUserDTO.getNickname()) ? adminUserDTO.getNickname() : adminUserDTO.getUsername());
            user.setAvatar(adminUserDTO.getAvatar());
            user.setSignature(adminUserDTO.getSignature());
            user.setLevel(adminUserDTO.getLevel() != null ? adminUserDTO.getLevel() : 1);
            user.setExperience(adminUserDTO.getExperience() != null ? adminUserDTO.getExperience() : 0);
            user.setFollowerCount(adminUserDTO.getFollowerCount() != null ? adminUserDTO.getFollowerCount() : 0);
            user.setFollowingCount(adminUserDTO.getFollowingCount() != null ? adminUserDTO.getFollowingCount() : 0);
            user.setPlayCount(adminUserDTO.getPlayCount() != null ? adminUserDTO.getPlayCount() : 0);
            user.setRole(adminUserDTO.getRole() != null ? adminUserDTO.getRole() : 0);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            
            userMapper.insert(user);
            return Result.success("用户创建成功");
        } catch (Exception e) {
            return Result.error("创建用户失败：" + e.getMessage());
        }
    }

    @PutMapping("/update/{userId}")
    public Result<String> updateUser(@PathVariable Long userId, @RequestBody AdminUserDTO adminUserDTO) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId);
            
            if (StringUtils.hasText(adminUserDTO.getNickname())) {
                if (adminUserDTO.getNickname().length() > 50) {
                    return Result.error("昵称长度不能超过50个字符");
                }
                updateWrapper.set(User::getNickname, adminUserDTO.getNickname());
            }
            
            if (StringUtils.hasText(adminUserDTO.getEmail())) {
                if (!adminUserDTO.getEmail().matches("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$")) {
                    return Result.error("邮箱格式不正确");
                }
                LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(User::getEmail, adminUserDTO.getEmail())
                        .ne(User::getId, userId);
                User existUser = userMapper.selectOne(queryWrapper);
                if (existUser != null) {
                    return Result.error("邮箱已被使用");
                }
                updateWrapper.set(User::getEmail, adminUserDTO.getEmail());
            }
            
            if (StringUtils.hasText(adminUserDTO.getPhone())) {
                if (!adminUserDTO.getPhone().matches("^1[3-9]\\d{9}$")) {
                    return Result.error("手机号格式不正确");
                }
                LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(User::getPhone, adminUserDTO.getPhone())
                        .ne(User::getId, userId);
                User existUser = userMapper.selectOne(queryWrapper);
                if (existUser != null) {
                    return Result.error("手机号已被使用");
                }
                updateWrapper.set(User::getPhone, adminUserDTO.getPhone());
            }
            
            if (StringUtils.hasText(adminUserDTO.getAvatar())) {
                updateWrapper.set(User::getAvatar, adminUserDTO.getAvatar());
            }
            
            if (adminUserDTO.getSignature() != null) {
                if (adminUserDTO.getSignature().length() > 200) {
                    return Result.error("个性签名长度不能超过200个字符");
                }
                updateWrapper.set(User::getSignature, adminUserDTO.getSignature());
            }
            
            if (adminUserDTO.getLevel() != null) {
                updateWrapper.set(User::getLevel, adminUserDTO.getLevel());
            }
            
            if (adminUserDTO.getExperience() != null) {
                updateWrapper.set(User::getExperience, adminUserDTO.getExperience());
            }
            
            if (adminUserDTO.getRole() != null) {
                updateWrapper.set(User::getRole, adminUserDTO.getRole());
            }
            
            if (StringUtils.hasText(adminUserDTO.getPassword())) {
                if (adminUserDTO.getPassword().length() < 6) {
                    return Result.error("密码长度不能少于6位");
                }
                updateWrapper.set(User::getPassword, passwordEncoder.encode(adminUserDTO.getPassword()));
            }
            
            updateWrapper.set(User::getUpdateTime, LocalDateTime.now());
            userMapper.update(null, updateWrapper);
            
            return Result.success("用户信息更新成功");
        } catch (Exception e) {
            return Result.error("更新用户信息失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{userId}")
    public Result<String> deleteUser(@PathVariable Long userId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            userMapper.deleteById(userId);
            return Result.success("用户删除成功");
        } catch (Exception e) {
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    @PutMapping("/role/{userId}")
    public Result<String> updateUserRole(@PathVariable Long userId, @RequestParam Integer role) {
        try {
            if (role == null || (role != 0 && role != 1)) {
                return Result.error("角色值无效，只能是0或1");
            }
            
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .set(User::getRole, role)
                    .set(User::getUpdateTime, LocalDateTime.now());
            userMapper.update(null, updateWrapper);
            
            return Result.success("用户角色更新成功");
        } catch (Exception e) {
            return Result.error("更新用户角色失败：" + e.getMessage());
        }
    }
}
