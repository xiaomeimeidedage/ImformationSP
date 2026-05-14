package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.CourseMaterial;
import com.campus.service.CourseMaterialService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
public class CourseMaterialController {

    @Autowired
    private CourseMaterialService courseMaterialService;

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @RequestParam("title") String title,
                         @RequestParam("courseName") String courseName,
                         @RequestParam("semester") String semester,
                         @RequestParam(value = "description", required = false) String description,
                         HttpServletRequest request) {
        
        // Check if user is teacher
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "只有教师可以上传资料");
        }

        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        CourseMaterial material = new CourseMaterial();
        material.setTitle(title);
        material.setCourseName(courseName);
        material.setSemester(semester);
        material.setDescription(description);
        material.setTeacherId(userId);

        return courseMaterialService.upload(file, material);
    }

    @GetMapping
    public Result<List<CourseMaterial>> list(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String courseName,
                                             @RequestParam(required = false) String semester,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size) {
        return courseMaterialService.list(keyword, courseName, semester, page, size);
    }

    @GetMapping("/download/{id}")
    public Result download(@PathVariable Long id) {
        return courseMaterialService.download(id);
    }
    
    @PutMapping("/update")
    public Result update(@RequestBody CourseMaterial material, HttpServletRequest request) {
        // Check permission
        CourseMaterial existing = courseMaterialService.getById(material.getId());
        if (existing == null) {
            return Result.error("资料不存在");
        }
        
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        // Only teacher (owner) or admin can update
        if ("ADMIN".equals(role) || (userId.equals(existing.getTeacherId()))) {
             return courseMaterialService.update(material);
        }
        return Result.error(403, "无权修改");
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        // Only teacher (owner) or admin can delete
        CourseMaterial material = courseMaterialService.getById(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        if ("ADMIN".equals(role) || (userId.equals(material.getTeacherId()))) {
            courseMaterialService.deleteMaterial(id);
            return Result.success("删除成功");
        }
        
        return Result.error(403, "无权删除");
    }
}
