package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.Project;
import com.campus.entity.ProjectMember;
import com.campus.entity.ProjectTask;
import com.campus.vo.ProjectDetailVO;
import com.campus.vo.ProjectVO;

import java.util.List;

public interface ProjectService extends IService<Project> {
    Result create(Project project);
    Result join(String inviteCode, Long userId);
    Result<List<ProjectVO>> listMyProjects(Long userId);
    Result<List<ProjectVO>> listAll(Long userId);
    Result<ProjectDetailVO> detail(Long projectId, Long userId);
    
    // Task related
    Result createTask(ProjectTask task);
    Result updateTaskStatus(Long taskId, String status);
    Result deleteTask(Long taskId);
    
    // Member related
    Result removeMember(Long projectId, Long userId, Long operatorId);
    
    Result deleteProject(Long projectId, Long userId);

    // Audit related
    Result<List<Project>> listForAudit(Long userId, String role, Integer status);
    Result auditProject(Long projectId, String status, String comment, Long auditorId);
}
