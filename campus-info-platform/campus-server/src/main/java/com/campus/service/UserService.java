package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.User;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    Result register(User user);
    Result updateProfile(User user);
    Result changePassword(Long userId, String oldPassword, String newPassword);
}
