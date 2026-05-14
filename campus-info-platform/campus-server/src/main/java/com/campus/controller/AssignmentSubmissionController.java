package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.AssignmentSubmission;
import com.campus.entity.User;
import com.campus.service.AssignmentSubmissionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class AssignmentSubmissionController {

    @Autowired
    private AssignmentSubmissionService submissionService;

    @PostMapping("/{assignmentId}")
    public Result submitAssignment(@PathVariable Long assignmentId, 
                                   @RequestBody SubmissionRequest submissionRequest,
                                   HttpServletRequest request) {
        User student = getUserFromRequest(request);
        return submissionService.submitAssignment(assignmentId, submissionRequest.getContent(), submissionRequest.getFiles(), student);
    }

    @GetMapping("/{assignmentId}/my")
    public Result<AssignmentSubmission> getMySubmission(@PathVariable Long assignmentId, HttpServletRequest request) {
        User student = getUserFromRequest(request);
        return submissionService.getSubmission(assignmentId, student);
    }

    @GetMapping("/{assignmentId}/all")
    public Result<List<AssignmentSubmission>> listSubmissions(@PathVariable Long assignmentId, HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        return submissionService.listSubmissions(assignmentId, teacher);
    }

    @PostMapping("/{submissionId}/grade")
    public Result gradeSubmission(@PathVariable Long submissionId, 
                                  @RequestParam String status,
                                  HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        return submissionService.gradeSubmission(submissionId, status, teacher);
    }

    private User getUserFromRequest(HttpServletRequest request) {
        User user = new User();
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj != null) {
            user.setId(Long.valueOf(userIdObj.toString()));
        }
        Object usernameObj = request.getAttribute("username");
        if (usernameObj != null) {
            user.setUsername(usernameObj.toString());
        }
        Object roleObj = request.getAttribute("role");
        if (roleObj != null) {
            user.setRole(roleObj.toString());
        }
        return user;
    }

    // Inner DTO class
    public static class SubmissionRequest {
        private String content;
        private List<String> files;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getFiles() { return files; }
        public void setFiles(List<String> files) { this.files = files; }
    }
}
