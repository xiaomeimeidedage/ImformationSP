package com.campus.controller;

import com.campus.common.Result;
import com.campus.dto.AssignmentDTO;
import com.campus.entity.Assignment;
import com.campus.entity.User;
import com.campus.service.AssignmentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @PostMapping
    public Result createAssignment(@RequestBody Assignment assignment, 
                                   @RequestParam(value = "files", required = false) String fileNames,
                                   HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        // Convert comma separated string to list manually if needed, or change service to accept list
        // Assuming service accepts List<String>, we split here
        List<String> fileList = null;
        if (fileNames != null && !fileNames.isEmpty()) {
            fileList = java.util.Arrays.asList(fileNames.split(","));
        }
        return assignmentService.createAssignment(assignment, fileList, teacher);
    }

    @PutMapping
    public Result updateAssignment(@RequestBody Assignment assignment, 
                                   @RequestParam(value = "files", required = false) String fileNames,
                                   HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        List<String> fileList = null;
        if (fileNames != null && !fileNames.isEmpty()) {
            fileList = java.util.Arrays.asList(fileNames.split(","));
        }
        return assignmentService.updateAssignment(assignment, fileList, teacher);
    }

    @GetMapping("/{id}")
    public Result<Assignment> getAssignment(@PathVariable Long id, HttpServletRequest request) {
        User user = getUserFromRequest(request);
        return assignmentService.getAssignment(id, user);
    }

    @GetMapping
    public Result<List<AssignmentDTO>> listAssignments(@RequestParam Long courseId, HttpServletRequest request) {
        User user = getUserFromRequest(request);
        return assignmentService.listAssignments(courseId, user);
    }

    @DeleteMapping("/{id}")
    public Result deleteAssignment(@PathVariable Long id, HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        return assignmentService.deleteAssignment(id, teacher);
    }

    @PostMapping("/{id}/publish")
    public Result publishAssignment(@PathVariable Long id, HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        return assignmentService.publishAssignment(id, teacher);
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
}
