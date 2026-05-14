package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.Course;
import com.campus.entity.User;
import com.campus.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public Result createCourse(@RequestBody Course course, HttpServletRequest request) {
        System.out.println("Entering createCourse: " + course);
        User teacher = getUserFromRequest(request);
        System.out.println("Teacher info: " + teacher);
        // Only teacher or admin can create course
        if (!"TEACHER".equals(teacher.getRole()) && !"ADMIN".equals(teacher.getRole())) {
            System.out.println("Permission denied. Role: " + teacher.getRole());
            return Result.error("只有教师或管理员可以创建课程");
        }
        return courseService.createCourse(course, teacher);
    }

    @PutMapping
    public Result updateCourse(@RequestBody Course course, HttpServletRequest request) {
        User teacher = getUserFromRequest(request);
        return courseService.updateCourse(course, teacher);
    }

    @GetMapping
    public Result<List<Course>> listCourses(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long teacherId) {
        return courseService.listCourses(keyword, teacherId);
    }

    @PostMapping("/{courseId}/enroll")
    public Result enroll(@PathVariable Long courseId, HttpServletRequest request) {
        User student = getUserFromRequest(request);
        return courseService.enrollStudent(courseId, student.getId());
    }

    @DeleteMapping("/{courseId}/unenroll")
    public Result unenroll(@PathVariable Long courseId, HttpServletRequest request) {
        User student = getUserFromRequest(request);
        return courseService.unenrollStudent(courseId, student.getId());
    }

    @GetMapping("/{courseId}/students")
    public Result<List<User>> getStudents(@PathVariable Long courseId, HttpServletRequest request) {
        User user = getUserFromRequest(request);
        // Basic check: should be teacher of course or admin
        // For simplicity, allowing any authenticated user to see for now, or check course ownership
        Course course = courseService.getById(courseId);
        if (course == null) return Result.error("课程不存在");
        
        if (!course.getTeacherId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
             return Result.error("无权查看学生名单");
        }
        
        return courseService.getEnrolledStudents(courseId);
    }

    @GetMapping("/my")
    public Result<List<Course>> getMyCourses(HttpServletRequest request) {
        User user = getUserFromRequest(request);
        if ("TEACHER".equals(user.getRole())) {
            return courseService.listCourses(null, user.getId());
        } else {
            return courseService.getStudentCourses(user.getId());
        }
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
