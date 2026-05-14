package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Project;
import com.campus.entity.ProjectApplication;
import com.campus.entity.ProjectMember;
import com.campus.mapper.ProjectApplicationMapper;
import com.campus.mapper.ProjectMapper;
import com.campus.mapper.ProjectMemberMapper;
import com.campus.service.NotificationService;
import com.campus.service.ProjectApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ProjectApplicationServiceImpl extends ServiceImpl<ProjectApplicationMapper, ProjectApplication> implements ProjectApplicationService {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProjectMemberMapper projectMemberMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Result apply(Long userId, Long projectId, String message) {
        // 1. Check if project exists
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            return Result.error("项目不存在");
        }

        // 2. Check if already a member
        ProjectMember member = projectMemberMapper.selectOne(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId));
        if (member != null) {
            return Result.error("您已经是该项目成员");
        }

        // 3. Check if pending application exists
        ProjectApplication existing = this.getOne(new LambdaQueryWrapper<ProjectApplication>()
                .eq(ProjectApplication::getProjectId, projectId)
                .eq(ProjectApplication::getUserId, userId)
                .eq(ProjectApplication::getStatus, "PENDING"));
        if (existing != null) {
            return Result.error("您已申请过该项目，请耐心等待审批");
        }

        // 4. Create application
        ProjectApplication application = new ProjectApplication();
        application.setProjectId(projectId);
        application.setUserId(userId);
        application.setMessage(message);
        application.setStatus("PENDING");
        application.setCreateTime(LocalDateTime.now());
        this.save(application);

        // 5. Notify project creator
        notificationService.create(project.getCreatorId(), "新成员申请加入",
                "用户申请加入您的项目《" + project.getName() + "》", "APPLICATION");

        return Result.success("申请已提交");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result approve(Long applicationId, Long userId, boolean approved) {
        ProjectApplication application = this.getById(applicationId);
        if (application == null) {
            return Result.error("申请不存在");
        }

        if (!"PENDING".equals(application.getStatus())) {
            return Result.error("该申请已被处理");
        }

        Project project = projectMapper.selectById(application.getProjectId());
        if (project == null) {
            return Result.error("项目不存在");
        }

        // Check permission (only creator can approve)
        if (!project.getCreatorId().equals(userId)) {
            return Result.error(403, "无权处理该申请");
        }

        if (approved) {
            // Update status
            application.setStatus("APPROVED");
            application.setUpdateTime(LocalDateTime.now());
            this.updateById(application);

            // Add to project member
            ProjectMember member = new ProjectMember();
            member.setProjectId(project.getId());
            member.setUserId(application.getUserId());
            member.setRole("MEMBER");
            member.setJoinTime(LocalDateTime.now());
            projectMemberMapper.insert(member);

            // Notify applicant
            notificationService.create(application.getUserId(), "申请通过",
                    "您申请加入项目《" + project.getName() + "》已通过", "SYSTEM");
        } else {
            // Reject
            application.setStatus("REJECTED");
            application.setUpdateTime(LocalDateTime.now());
            this.updateById(application);

            // Notify applicant
            notificationService.create(application.getUserId(), "申请被拒绝",
                    "您申请加入项目《" + project.getName() + "》被拒绝", "SYSTEM");
        }

        return Result.success("处理成功");
    }

    @Override
    public Result<List<Map<String, Object>>> getReceivedApplications(Long userId) {
        return Result.success(this.baseMapper.selectPendingApplicationsByCreator(userId));
    }

    @Override
    public Result<List<Map<String, Object>>> getMyApplications(Long userId) {
        return Result.success(this.baseMapper.selectMyApplications(userId));
    }

    @Override
    public Long countPending(Long userId) {
        return this.baseMapper.countPendingByCreator(userId);
    }
}
