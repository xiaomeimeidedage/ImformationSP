package com.campus.controller;

import com.campus.common.Result;
import com.campus.service.ProjectApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project-applications")
public class ProjectApplicationController {

    @Autowired
    private ProjectApplicationService projectApplicationService;

    @PostMapping("/apply")
    public Result apply(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        Object projectIdObj = payload.get("projectId");
        if (projectIdObj == null) {
            return Result.error("项目ID不能为空");
        }
        Long projectId = Long.valueOf(projectIdObj.toString());
        
        String message = (String) payload.get("message");
        return projectApplicationService.apply(userId, projectId, message);
    }

    @PostMapping("/approve")
    public Result approve(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        
        Object applicationIdObj = payload.get("applicationId");
        if (applicationIdObj == null) {
            return Result.error("申请ID不能为空");
        }
        Long applicationId = Long.valueOf(applicationIdObj.toString());
        
        Object approvedObj = payload.get("approved");
        if (approvedObj == null) {
            return Result.error("审批结果不能为空");
        }
        boolean approved = Boolean.valueOf(approvedObj.toString());
        
        return projectApplicationService.approve(applicationId, userId, approved);
    }

    @GetMapping("/received")
    public Result<List<Map<String, Object>>> getReceivedApplications(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectApplicationService.getReceivedApplications(userId);
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyApplications(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectApplicationService.getMyApplications(userId);
    }
}
