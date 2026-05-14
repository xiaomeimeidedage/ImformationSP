package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.AssignmentSubmission;
import com.campus.entity.User;
import java.util.List;

public interface AssignmentSubmissionService extends IService<AssignmentSubmission> {
    /**
     * Submit an assignment (create or update submission)
     */
    Result submitAssignment(Long assignmentId, String content, List<String> fileNames, User student);

    /**
     * Get student's submission for an assignment
     */
    Result<AssignmentSubmission> getSubmission(Long assignmentId, User student);

    /**
     * List all submissions for an assignment (Teacher view)
     */
    Result<List<AssignmentSubmission>> listSubmissions(Long assignmentId, User teacher);

    /**
     * Grade a submission (Teacher only)
     */
    Result gradeSubmission(Long submissionId, String status, User teacher);
}
