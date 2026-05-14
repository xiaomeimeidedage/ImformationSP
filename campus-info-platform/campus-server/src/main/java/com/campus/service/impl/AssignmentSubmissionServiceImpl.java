package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Assignment;
import com.campus.entity.AssignmentSubmission;
import com.campus.entity.Course;
import com.campus.entity.User;
import com.campus.mapper.AssignmentSubmissionMapper;
import com.campus.service.AssignmentFileService;
import com.campus.service.AssignmentService;
import com.campus.service.AssignmentSubmissionService;
import com.campus.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentSubmissionServiceImpl extends ServiceImpl<AssignmentSubmissionMapper, AssignmentSubmission> implements AssignmentSubmissionService {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AssignmentFileService assignmentFileService;

    @Override
    @Transactional
    public Result submitAssignment(Long assignmentId, String content, List<String> fileNames, User student) {
        Assignment assignment = assignmentService.getById(assignmentId);
        if (assignment == null || Boolean.TRUE.equals(assignment.getDeleted()) || !"PUBLISHED".equals(assignment.getStatus())) {
            return Result.error("作业不可用");
        }

        // Check if student enrolled
        if (!courseService.isStudentEnrolled(assignment.getCourseId(), student.getId())) {
            return Result.error("未选修该课程，无法提交");
        }

        // Check deadline
        if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
            return Result.error("作业已截止，无法提交");
        }

        // Check existing submission
        LambdaQueryWrapper<AssignmentSubmission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssignmentSubmission::getAssignmentId, assignmentId)
                    .eq(AssignmentSubmission::getStudentId, student.getId())
                    .eq(AssignmentSubmission::getDeleted, false);
        AssignmentSubmission existing = this.getOne(queryWrapper);

        if (existing != null) {
            // Update version
            existing.setVersion(existing.getVersion() + 1);
            existing.setContent(content);
            existing.setSubmittedAt(LocalDateTime.now());
            existing.setStatus("SUBMITTED");
            this.updateById(existing);
            
            // Update files
            if (fileNames != null) {
                assignmentFileService.deleteFiles(existing.getId(), "SUBMISSION");
                assignmentFileService.saveFiles(existing.getId(), "SUBMISSION", fileNames);
            }
        } else {
            // Create new
            AssignmentSubmission submission = new AssignmentSubmission();
            submission.setAssignmentId(assignmentId);
            submission.setStudentId(student.getId());
            submission.setContent(content);
            submission.setStatus("SUBMITTED");
            submission.setVersion(1);
            submission.setSubmittedAt(LocalDateTime.now());
            submission.setDeleted(false);
            this.save(submission);

            if (fileNames != null) {
                assignmentFileService.saveFiles(submission.getId(), "SUBMISSION", fileNames);
            }
        }

        return Result.success("作业提交成功");
    }

    @Override
    public Result<AssignmentSubmission> getSubmission(Long assignmentId, User student) {
        LambdaQueryWrapper<AssignmentSubmission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssignmentSubmission::getAssignmentId, assignmentId)
                    .eq(AssignmentSubmission::getStudentId, student.getId())
                    .eq(AssignmentSubmission::getDeleted, false);
        AssignmentSubmission submission = this.getOne(queryWrapper);
        if (submission == null) {
            // Return empty or null data instead of error if just checking status
            return Result.success(null); 
        }
        return Result.success(submission);
    }

    @Override
    public Result<List<AssignmentSubmission>> listSubmissions(Long assignmentId, User teacher) {
        Assignment assignment = assignmentService.getById(assignmentId);
        if (assignment == null) return Result.error("作业不存在");
        
        // Permission check
        if (!assignment.getCreatedBy().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权查看提交记录");
        }

        LambdaQueryWrapper<AssignmentSubmission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssignmentSubmission::getAssignmentId, assignmentId)
                    .eq(AssignmentSubmission::getDeleted, false);
        
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result gradeSubmission(Long submissionId, String status, User teacher) {
        AssignmentSubmission submission = this.getById(submissionId);
        if (submission == null) return Result.error("提交记录不存在");

        Assignment assignment = assignmentService.getById(submission.getAssignmentId());
        if (!assignment.getCreatedBy().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权评分");
        }

        submission.setStatus(status); // e.g. "GRADED", "RETURNED"
        this.updateById(submission);
        return Result.success("评分状态更新成功");
    }
}
