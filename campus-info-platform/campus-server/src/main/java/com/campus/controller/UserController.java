package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.User;
import com.campus.service.UserService;
import com.campus.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        User dbUser = userService.getByUsername(user.getUsername());
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        // In real world, use BCrypt
        if (!dbUser.getPassword().equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        
        String token = jwtUtil.generateToken(dbUser.getId(), dbUser.getUsername(), dbUser.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", dbUser);
        
        return Result.success(data);
    }
    
    @Value("${file.upload-allow-extensions:.jpg,.png}")
    private String allowedExtensions;

    @PostMapping("/upload-avatar")
    public Result uploadAvatar(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        
        if (!allowedExtensions.contains(fileExtension)) {
            return Result.error("不支持的文件类型");
        }
        
        // Simplified upload logic, reuse from ExcellentWorkController if possible or duplicate
        // For now, duplicate simple logic
        try {
            // Re-use already extracted extension (but we need the original case one for saving if we want to keep it, 
            // or just use the lowercase one. Let's use the lowercase one we already have for consistency)
            
            String newFilename = java.util.UUID.randomUUID().toString() + fileExtension;
            
            java.io.File dest = new java.io.File("uploads", newFilename);
            if (!dest.isAbsolute()) {
                dest = new java.io.File(System.getProperty("user.dir"), "uploads/" + newFilename);
            }
            
            if (!dest.getParentFile().exists()) dest.getParentFile().mkdirs();
            file.transferTo(dest);
            return Result.success(newFilename);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        return userService.register(user);
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody User user, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        user.setId(userId);
        return userService.updateProfile(user);
    }

    @PutMapping("/password")
    public Result changePassword(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        String oldPassword = payload.get("oldPassword");
        String newPassword = payload.get("newPassword");
        return userService.changePassword(userId, oldPassword, newPassword);
    }
}
