package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.AcademicResource;
import com.campus.service.AcademicResourceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic-resources")
public class AcademicResourceController {

    @Autowired
    private AcademicResourceService academicResourceService;

    @PostMapping("/submit")
    public Result submit(@RequestBody AcademicResource resource, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        resource.setSubmitterId(userId);
        return academicResourceService.submit(resource);
    }

    @PutMapping("/audit/{id}")
    public Result audit(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        // Only teacher or admin can audit
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权操作");
        }
        return academicResourceService.audit(id, status);
    }

    @GetMapping
    public Result<List<AcademicResource>> list(@RequestParam(required = false) String category,
                                               @RequestParam(required = false) Integer status) {
        return academicResourceService.list(category, status);
    }

    @GetMapping("/my")
    public Result<List<AcademicResource>> listMy(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return academicResourceService.listMy(userId);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        // Only teacher or admin can delete
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权操作");
        }
        academicResourceService.removeById(id);
        return Result.success("删除成功");
    }
}
