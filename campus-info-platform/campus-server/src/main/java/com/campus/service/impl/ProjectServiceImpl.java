package com.campus.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Project;
import com.campus.entity.ProjectMember;
import com.campus.entity.ProjectTask;
import com.campus.entity.User;
import com.campus.mapper.ProjectMapper;
import com.campus.mapper.ProjectMemberMapper;
import com.campus.mapper.ProjectTaskMapper;
import com.campus.mapper.UserMapper;
import com.campus.service.ProjectService;
import com.campus.vo.MemberVO;
import com.campus.vo.ProjectDetailVO;
import com.campus.vo.ProjectVO;
import org.springframework.beans.BeanUtils;
import com.campus.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.campus.entity.ProjectAuditLog;
import com.campus.mapper.ProjectAuditLogMapper;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ProjectMemberMapper projectMemberMapper;
    
    @Autowired
    private ProjectTaskMapper projectTaskMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private ProjectAuditLogMapper projectAuditLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result create(Project project) {
        // Generate Invite Code
        project.setInviteCode(RandomUtil.randomString(6).toUpperCase());
        project.setCreateTime(LocalDateTime.now());
        project.setDeleted(false);
        project.setStatus("PENDING"); // Default status
        this.save(project);

        // Add creator as LEADER
        ProjectMember member = new ProjectMember();
        member.setProjectId(project.getId());
        member.setUserId(project.getCreatorId());
        member.setRole("LEADER");
        member.setJoinTime(LocalDateTime.now());
        projectMemberMapper.insert(member);
        
        // Log creation audit
        ProjectAuditLog log = new ProjectAuditLog();
        log.setProjectId(project.getId());
        log.setOldStatus(null);
        log.setNewStatus("PENDING");
        log.setOperatorId(project.getCreatorId());
        log.setComment("Create project");
        log.setCreateTime(LocalDateTime.now());
        projectAuditLogMapper.insert(log);

        return Result.success(project.getId());
    }

    @Override
    public Result<List<Project>> listForAudit(Long userId, String role, Integer status) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        
        // If student, only see own projects
        if ("STUDENT".equals(role)) {
            wrapper.eq(Project::getCreatorId, userId);
        }
        
        if (status != null) {
            String statusStr = "PENDING";
            if (status == 1) statusStr = "APPROVED";
            else if (status == 2) statusStr = "REJECTED";
            else if (status == 0) statusStr = "PENDING";
            
            wrapper.eq(Project::getStatus, statusStr);
        }
        
        wrapper.orderByDesc(Project::getCreateTime);
        return Result.success(this.list(wrapper));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result auditProject(Long projectId, String status, String comment, Long auditorId) {
        Project project = this.getById(projectId);
        if (project == null) return Result.error("项目不存在");
        
        String oldStatus = project.getStatus();
        
        // Update project
        project.setStatus(status);
        project.setAuditComment(comment);
        project.setAuditTime(LocalDateTime.now());
        project.setAuditorId(auditorId);
        this.updateById(project);
        
        // Log audit
        ProjectAuditLog log = new ProjectAuditLog();
        log.setProjectId(projectId);
        log.setOldStatus(oldStatus);
        log.setNewStatus(status);
        log.setOperatorId(auditorId);
        log.setComment(comment);
        log.setCreateTime(LocalDateTime.now());
        projectAuditLogMapper.insert(log);
        
        // Notification
        String title = "APPROVED".equals(status) ? "项目审核通过" : "项目审核驳回";
        notificationService.create(project.getCreatorId(), title, 
            "您的项目《" + project.getName() + "》" + (status.equals("APPROVED") ? "已通过审核。" : "被驳回。意见：" + comment),
            "SYSTEM");
            
        return Result.success("操作成功");
    }

    @Override
    public Result join(String inviteCode, Long userId) {
        Project project = this.getOne(new LambdaQueryWrapper<Project>().eq(Project::getInviteCode, inviteCode));
        if (project == null) {
            return Result.error("邀请码无效");
        }
        
        // Check if already joined
        ProjectMember exists = projectMemberMapper.selectOne(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, project.getId())
                .eq(ProjectMember::getUserId, userId));
        if (exists != null) {
            return Result.error("您已加入该项目");
        }
        
        ProjectMember member = new ProjectMember();
        member.setProjectId(project.getId());
        member.setUserId(userId);
        member.setRole("MEMBER");
        member.setJoinTime(LocalDateTime.now());
        projectMemberMapper.insert(member);
        
        return Result.success("加入成功");
    }

    @Override
    public Result<List<ProjectVO>> listMyProjects(Long userId) {
        List<ProjectMember> members = projectMemberMapper.selectList(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getUserId, userId));
        if (members.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        List<Long> projectIds = members.stream().map(ProjectMember::getProjectId).collect(Collectors.toList());
        List<Project> projects = this.listByIds(projectIds);
        
        // Filter APPROVED only for general list, but maybe allow creator to see?
        // Requirement says "prohibit display in Project Collaboration page".
        // If listMyProjects is used in "My Projects" tab of collaboration page, then yes, filter APPROVED.
        projects = projects.stream()
                .filter(p -> "APPROVED".equals(p.getStatus()))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
        
        List<ProjectVO> voList = projects.stream().map(p -> {
            ProjectVO vo = new ProjectVO();
            BeanUtils.copyProperties(p, vo);
            // find my role
            members.stream().filter(m -> m.getProjectId().equals(p.getId())).findFirst().ifPresent(m -> vo.setMyRole(m.getRole()));
            return vo;
        }).collect(Collectors.toList());
        
        return Result.success(voList);
    }

    @Override
    public Result<List<ProjectVO>> listAll(Long userId) {
        // 1. Get joined project IDs and roles
        List<ProjectMember> members = projectMemberMapper.selectList(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getUserId, userId));
        Map<Long, String> joinedProjectMap = members.stream()
                .collect(Collectors.toMap(ProjectMember::getProjectId, ProjectMember::getRole));
        
        // 2. Query all projects
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getStatus, "APPROVED"); // Only approved projects
        wrapper.orderByDesc(Project::getCreateTime);
        List<Project> projects = this.list(wrapper);
        
        // 3. Convert to VO and set myRole
        List<ProjectVO> voList = projects.stream().map(p -> {
            ProjectVO vo = new ProjectVO();
            BeanUtils.copyProperties(p, vo);
            vo.setMyRole(joinedProjectMap.get(p.getId()));
            return vo;
        }).collect(Collectors.toList());
        
        return Result.success(voList);
    }

    @Override
    public Result<ProjectDetailVO> detail(Long projectId, Long userId) {
        Project project = this.getById(projectId);
        if (project == null) {
            return Result.error("项目不存在");
        }
        
        // Check permission
        ProjectMember myMember = projectMemberMapper.selectOne(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId));
        if (myMember == null) {
            return Result.error(403, "您不是该项目成员");
        }
        
        ProjectDetailVO vo = new ProjectDetailVO();
        BeanUtils.copyProperties(project, vo);
        vo.setMyRole(myMember.getRole());
        
        // Get Tasks
        List<ProjectTask> tasks = projectTaskMapper.selectList(new LambdaQueryWrapper<ProjectTask>().eq(ProjectTask::getProjectId, projectId));
        vo. setTasks(tasks);
        
        // Get Members
        List<ProjectMember> memberList = projectMemberMapper.selectList(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getProjectId, projectId));
        List<Long> userIds = memberList.stream().map(ProjectMember::getUserId).collect(Collectors.toList());
        List<User> users = userMapper.selectBatchIds(userIds);
        
        List<MemberVO> memberVOs = memberList.stream().map(m -> {
            MemberVO mVo = new MemberVO();
            mVo.setUserId(m.getUserId());
            mVo.setRole(m.getRole());
            users.stream().filter(u -> u.getId().equals(m.getUserId())).findFirst().ifPresent(u -> {
                mVo.setUsername(u.getUsername());
                mVo.setRealName(u.getRealName());
                mVo.setAvatar(u.getAvatar());
            });
            return mVo;
        }).collect(Collectors.toList());
        
        vo.setMembers(memberVOs);
        
        return Result.success(vo);
    }

    @Override
    public Result createTask(ProjectTask task) {
        task.setStatus("TODO");
        task.setCreateTime(LocalDateTime.now());
        projectTaskMapper.insert(task);
        
        // Notification
        if (task.getAssigneeId() != null) {
            Project project = this.getById(task.getProjectId());
            String projectName = project != null ? project.getName() : "项目";
            notificationService.create(task.getAssigneeId(), "新任务通知", 
                "您在项目《" + projectName + "》中有新任务：" + task.getTitle(), "TASK");
        }
        
        return Result.success("任务创建成功");
    }

    @Override
    public Result updateTaskStatus(Long taskId, String status) {
        ProjectTask task = projectTaskMapper.selectById(taskId);
        if (task == null) return Result.error("任务不存在");
        task.setStatus(status);
        projectTaskMapper.updateById(task);
        return Result.success("状态更新成功");
    }

    @Override
    public Result deleteTask(Long taskId) {
        projectTaskMapper.deleteById(taskId);
        return Result.success("任务删除成功");
    }

    @Override
    public Result removeMember(Long projectId, Long userId, Long operatorId) {
        // Check operator permission (must be LEADER)
        ProjectMember operator = projectMemberMapper.selectOne(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, operatorId));
        
        if (operator == null || !"LEADER".equals(operator.getRole())) {
            return Result.error(403, "只有组长可以移除成员");
        }
        
        if (userId.equals(operatorId)) {
            return Result.error("不能移除自己");
        }
        
        projectMemberMapper.delete(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId));
        
        return Result.success("移除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteProject(Long projectId, Long userId) {
        Project project = this.getById(projectId);
        if (project == null) {
            return Result.error("项目不存在");
        }

        // Only creator can delete
        if (!project.getCreatorId().equals(userId)) {
            return Result.error(403, "只有项目创建者可以删除项目");
        }

        // Delete tasks
        projectTaskMapper.delete(new LambdaQueryWrapper<ProjectTask>().eq(ProjectTask::getProjectId, projectId));

        // Delete members
        projectMemberMapper.delete(new LambdaQueryWrapper<ProjectMember>().eq(ProjectMember::getProjectId, projectId));

        // Delete project
        this.removeById(projectId);

        return Result.success("删除成功");
    }
}
