package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.User;
import com.campus.mapper.UserMapper;
import com.campus.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getByUsername(String username) {
        return this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    @Override
    public Result register(User user) {
        User exists = getByUsername(user.getUsername());
        if (exists != null) {
            return Result.error("用户名已存在");
        }
        
        user.setCreateTime(LocalDateTime.now());
        // In real world, encrypt password
        this.save(user);
        return Result.success("注册成功");
    }

    @Override
    public Result updateProfile(User user) {
        User dbUser = this.getById(user.getId());
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getRealName() != null) dbUser.setRealName(user.getRealName());
        if (user.getAvatar() != null) dbUser.setAvatar(user.getAvatar());
        
        this.updateById(dbUser);
        return Result.success(dbUser); // Return updated user info
    }

    @Override
    public Result changePassword(Long userId, String oldPassword, String newPassword) {
        User dbUser = this.getById(userId);
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        
        if (!dbUser.getPassword().equals(oldPassword)) {
            return Result.error("旧密码错误");
        }
        
        dbUser.setPassword(newPassword);
        this.updateById(dbUser);
        return Result.success("密码修改成功");
    }
}
