package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.Project;
import com.campus.entity.ProjectTask;
import com.campus.service.ProjectService;
import com.campus.vo.ProjectDetailVO;
import com.campus.vo.ProjectVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @PostMapping("/create")
    public Result create(@RequestBody Project project, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        project.setCreatorId(userId);
        return projectService.create(project);
    }

    @PostMapping("/join")
    public Result join(@RequestParam String inviteCode, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.join(inviteCode, userId);
    }

    @GetMapping("/my")
    public Result<List<ProjectVO>> listMyProjects(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.listMyProjects(userId);
    }

    @GetMapping("/all")
    public Result<List<ProjectVO>> listAllProjects(HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.listAll(userId);
    }

    @GetMapping("/{id}")
    public Result<ProjectDetailVO> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.detail(id, userId);
    }

    @PostMapping("/tasks")
    public Result createTask(@RequestBody ProjectTask task) {
        return projectService.createTask(task);
    }

    @PutMapping("/tasks/{id}/status")
    public Result updateTaskStatus(@PathVariable Long id, @RequestBody java.util.Map<String, String> payload) {
        String status = payload.get("status");
        return projectService.updateTaskStatus(id, status);
    }
    
    @DeleteMapping("/tasks/{id}")
    public Result deleteTask(@PathVariable Long id) {
        return projectService.deleteTask(id);
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public Result removeMember(@PathVariable Long projectId, @PathVariable Long userId, HttpServletRequest request) {
        Long operatorId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.removeMember(projectId, userId, operatorId);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        return projectService.deleteProject(id, userId);
    }

    @GetMapping("/audit/list")
    public Result<List<Project>> listForAudit(@RequestParam(required = false) Integer status, HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        String role = request.getAttribute("role").toString();
        return projectService.listForAudit(userId, role, status);
    }

    @PostMapping("/{id}/audit")
    public Result audit(@PathVariable Long id, @RequestBody java.util.Map<String, Object> payload, HttpServletRequest request) {
        Long auditorId = Long.valueOf(request.getAttribute("userId").toString());
        String status = (String) payload.get("status");
        String comment = (String) payload.get("comment");
        return projectService.auditProject(id, status, comment, auditorId);
    }
}
