package com.campus.controller;

import com.campus.common.Public;
import com.campus.common.Result;
import com.campus.entity.ExcellentWork;
import com.campus.service.ExcellentWorkService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/excellent-works")
public class ExcellentWorkController {

    @Autowired
    private ExcellentWorkService excellentWorkService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @PostMapping("/upload-image")
    public Result uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString() + fileExtension;
        File dest = new File(dir, newFilename);

        try {
            file.transferTo(dest);
            return Result.success(newFilename);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/submit")
    public Result submit(@RequestBody ExcellentWork work, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        String username = (String) request.getAttribute("username");
        work.setAuthorId(userId);
        if (work.getAuthorName() == null) {
            work.setAuthorName(username); // Simplified, usually fetch real name
        }
        return excellentWorkService.submit(work);
    }

    @PutMapping("/audit/{id}")
    public Result audit(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权操作");
        }
        return excellentWorkService.audit(id, status);
    }

    @Public
    @GetMapping
    public Result<List<ExcellentWork>> list(@RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String category) {
        return excellentWorkService.list(status, keyword, category);
    }

    @GetMapping("/my")
    public Result<List<ExcellentWork>> listMy(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return excellentWorkService.listMy(userId);
    }

    @Public
    @GetMapping("/{id}")
    public Result<ExcellentWork> detail(@PathVariable Long id) {
        return excellentWorkService.detail(id);
    }

    @PostMapping("/like/{id}")
    public Result like(@PathVariable Long id) {
        return excellentWorkService.like(id);
    }
    
    @PutMapping("/update")
    public Result update(@RequestBody ExcellentWork work, HttpServletRequest request) {
        // Check permission
        ExcellentWork existing = excellentWorkService.getById(work.getId());
        if (existing == null) {
            return Result.error("作品不存在");
        }
        
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        if ("ADMIN".equals(role) || "TEACHER".equals(role) || userId.equals(existing.getAuthorId())) {
             return excellentWorkService.update(work);
        }
        return Result.error(403, "无权修改");
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        // Only author, teacher or admin can delete
        ExcellentWork work = excellentWorkService.getById(id);
        if (work == null) {
            return Result.error("作品不存在");
        }
        
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        if ("ADMIN".equals(role) || "TEACHER".equals(role) || (userId.equals(work.getAuthorId()))) {
            excellentWorkService.removeById(id);
            return Result.success("删除成功");
        }
        return Result.error(403, "无权删除");
    }
}
