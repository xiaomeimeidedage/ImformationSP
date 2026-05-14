package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.dto.AssignmentDTO;
import com.campus.entity.Assignment;
import com.campus.entity.AssignmentSubmission;
import com.campus.entity.Course;
import com.campus.entity.User;
import com.campus.mapper.AssignmentMapper;
import com.campus.service.AssignmentFileService;
import com.campus.service.AssignmentService;
import com.campus.service.AssignmentSubmissionService;
import com.campus.service.CourseService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssignmentServiceImpl extends ServiceImpl<AssignmentMapper, Assignment> implements AssignmentService {

    @Autowired
    private CourseService courseService;

    @Autowired
    private AssignmentFileService assignmentFileService;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private AssignmentSubmissionService assignmentSubmissionService;


    @Override
    @Transactional
    public Result createAssignment(Assignment assignment, List<String> fileNames, User teacher) {
        if (assignment == null || assignment.getCourseId() == null || assignment.getTitle() == null) {
            return Result.error("作业信息不完整");
        }

        Course course = courseService.getById(assignment.getCourseId());
        if (course == null) {
            return Result.error("课程不存在");
        }
        if (!course.getTeacherId().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权发布作业");
        }

        assignment.setCreatedBy(teacher.getId());
        assignment.setCreateTime(LocalDateTime.now());
        // Default to PUBLISHED as the UI "Publish" button implies immediate publication
        if (assignment.getStatus() == null) {
            assignment.setStatus("PUBLISHED");
        }
        assignment.setDeleted(false);
        this.save(assignment);

        if (fileNames != null && !fileNames.isEmpty()) {
            assignmentFileService.saveFiles(assignment.getId(), "ASSIGNMENT", fileNames);
        }

        return Result.success("作业创建成功");
    }

    @Override
    @Transactional
    public Result updateAssignment(Assignment assignment, List<String> newFileNames, User teacher) {
        Assignment existing = this.getById(assignment.getId());
        if (existing == null || Boolean.TRUE.equals(existing.getDeleted())) {
            return Result.error("作业不存在");
        }
        if (!existing.getCreatedBy().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权修改此作业");
        }

        if (assignment.getTitle() != null) existing.setTitle(assignment.getTitle());
        if (assignment.getDescription() != null) existing.setDescription(assignment.getDescription());
        if (assignment.getDeadline() != null) existing.setDeadline(assignment.getDeadline());

        existing.setUpdateTime(LocalDateTime.now());
        this.updateById(existing);

        if (newFileNames != null && !newFileNames.isEmpty()) {
            // Option: Replace all or Append? Usually replace for simplicity in edit mode
            assignmentFileService.deleteFiles(existing.getId(), "ASSIGNMENT");
            assignmentFileService.saveFiles(existing.getId(), "ASSIGNMENT", newFileNames);
        }

        return Result.success("作业更新成功");
    }

    @Override
    public Result<Assignment> getAssignment(Long id, User user) {
        Assignment assignment = this.getById(id);
        if (assignment == null || Boolean.TRUE.equals(assignment.getDeleted())) {
            return Result.error("作业不存在");
        }

        // Check permission
        boolean isTeacher = assignment.getCreatedBy().equals(user.getId()) || "ADMIN".equals(user.getRole());
        boolean isStudentEnrolled = courseService.isStudentEnrolled(assignment.getCourseId(), user.getId());

        if (!isTeacher && !isStudentEnrolled) {
            return Result.error("无权查看此作业");
        }

        // Return assignment (could fetch files here and attach if using DTO, but for now returning Entity)
        return Result.success(assignment);
    }

    @Override
    public Result<List<AssignmentDTO>> listAssignments(Long courseId, User user) {
        // Permission check
        Course course = courseService.getById(courseId);
        if (course == null) return Result.error("课程不存在");

        boolean isTeacher = course.getTeacherId().equals(user.getId()) || "ADMIN".equals(user.getRole());
        boolean isStudentEnrolled = courseService.isStudentEnrolled(courseId, user.getId());

        if (!isTeacher && !isStudentEnrolled) {
            return Result.error("无权查看此课程作业");
        }

        LambdaQueryWrapper<Assignment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Assignment::getCourseId, courseId)
                    .eq(Assignment::getDeleted, false);
        
        if (!isTeacher) {
            // Students only see PUBLISHED assignments
            queryWrapper.eq(Assignment::getStatus, "PUBLISHED");
        }

        queryWrapper.orderByDesc(Assignment::getCreateTime);
        List<Assignment> assignments = this.list(queryWrapper);
        
        List<AssignmentDTO> dtos = new ArrayList<>();
        if (assignments != null && !assignments.isEmpty()) {
            for (Assignment assignment : assignments) {
                AssignmentDTO dto = new AssignmentDTO();
                BeanUtils.copyProperties(assignment, dto);
                dto.setIsSubmitted(false); // Default
                dtos.add(dto);
            }

            if (!isTeacher) {
                // Check submission status for student
                List<Long> assignmentIds = dtos.stream().map(Assignment::getId).collect(Collectors.toList());
                
                LambdaQueryWrapper<AssignmentSubmission> subWrapper = new LambdaQueryWrapper<>();
                subWrapper.in(AssignmentSubmission::getAssignmentId, assignmentIds)
                          .eq(AssignmentSubmission::getStudentId, user.getId())
                          .eq(AssignmentSubmission::getDeleted, false);
                
                List<AssignmentSubmission> submissions = assignmentSubmissionService.list(subWrapper);
                
                if (submissions != null) {
                    Map<Long, AssignmentSubmission> subMap = submissions.stream()
                        .collect(Collectors.toMap(AssignmentSubmission::getAssignmentId, Function.identity(), (existing, replacement) -> existing));
                        
                    for (AssignmentDTO dto : dtos) {
                        if (subMap.containsKey(dto.getId())) {
                            dto.setIsSubmitted(true);
                            dto.setSubmissionStatus(subMap.get(dto.getId()).getStatus());
                        }
                    }
                }
            }
        }
        
        return Result.success(dtos);
    }

    @Override
    public Result deleteAssignment(Long id, User teacher) {
        Assignment assignment = this.getById(id);
        if (assignment == null) return Result.error("作业不存在");
        
        if (!assignment.getCreatedBy().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权删除");
        }

        assignment.setDeleted(true);
        this.updateById(assignment);
        return Result.success("删除成功");
    }

    @Override
    public Result publishAssignment(Long id, User teacher) {
        Assignment assignment = this.getById(id);
        if (assignment == null) return Result.error("作业不存在");
        
        if (!assignment.getCreatedBy().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权发布");
        }

        assignment.setStatus("PUBLISHED");
        this.updateById(assignment);
        
        // TODO: Trigger notification service here
        
        return Result.success("发布成功");
    }
}
