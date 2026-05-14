package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.dto.AssignmentDTO;
import com.campus.entity.Assignment;
import com.campus.entity.User;
import java.util.List;

public interface AssignmentService extends IService<Assignment> {
    /**
     * Create a new assignment
     */
    Result createAssignment(Assignment assignment, List<String> fileNames, User teacher);

    /**
     * Update an existing assignment
     */
    Result updateAssignment(Assignment assignment, List<String> newFileNames, User teacher);

    /**
     * Get assignment details
     */
    Result<Assignment> getAssignment(Long id, User user);

    /**
     * List assignments for a course
     */
    Result<List<AssignmentDTO>> listAssignments(Long courseId, User user);

    /**
     * Delete assignment (Soft delete)
     */
    Result deleteAssignment(Long id, User teacher);
    
    /**
     * Publish an assignment (change status to PUBLISHED and notify students)
     */
    Result publishAssignment(Long id, User teacher);
}
