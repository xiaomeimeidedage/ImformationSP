package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.Course;
import com.campus.entity.CourseEnrollment;
import com.campus.entity.User;
import java.util.List;

public interface CourseService extends IService<Course> {
    /**
     * Create a new course
     */
    Result createCourse(Course course, User teacher);
    
    /**
     * Update course details
     */
    Result updateCourse(Course course, User teacher);
    
    /**
     * List all courses with optional filters
     */
    Result<List<Course>> listCourses(String keyword, Long teacherId);
    
    /**
     * Enroll a student in a course
     */
    Result enrollStudent(Long courseId, Long studentId);
    
    /**
     * Remove a student from a course
     */
    Result unenrollStudent(Long courseId, Long studentId);
    
    /**
     * Get list of students enrolled in a course
     */
    Result<List<User>> getEnrolledStudents(Long courseId);
    
    /**
     * Get list of courses a student is enrolled in
     */
    Result<List<Course>> getStudentCourses(Long studentId);
    
    /**
     * Check if a student is enrolled in a course
     */
    boolean isStudentEnrolled(Long courseId, Long studentId);
}
