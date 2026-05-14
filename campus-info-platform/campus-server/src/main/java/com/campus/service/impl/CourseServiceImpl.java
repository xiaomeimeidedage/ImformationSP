package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Course;
import com.campus.entity.CourseEnrollment;
import com.campus.entity.User;
import com.campus.mapper.CourseEnrollmentMapper;
import com.campus.mapper.CourseMapper;
import com.campus.mapper.UserMapper;
import com.campus.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Autowired
    private CourseEnrollmentMapper courseEnrollmentMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result createCourse(Course course, User teacher) {
        if (course == null || !StringUtils.hasText(course.getName()) || !StringUtils.hasText(course.getCode())) {
            return Result.error("课程名称和代码不能为空");
        }
        
        // Check if code exists
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Course::getCode, course.getCode());
        if (this.count(queryWrapper) > 0) {
            return Result.error("课程代码已存在");
        }

        if (teacher == null || teacher.getId() == null) {
            return Result.error("教师信息无效，请重新登录");
        }

        course.setTeacherId(teacher.getId());
        course.setCreateTime(LocalDateTime.now());
        this.save(course);
        return Result.success("课程创建成功");
    }

    @Override
    public Result updateCourse(Course course, User teacher) {
        if (course.getId() == null) {
            return Result.error("ID不能为空");
        }
        Course existing = this.getById(course.getId());
        if (existing == null) {
            return Result.error("课程不存在");
        }
        // Only creator (teacher) or admin can update
        // Assuming role check is done in controller or here if User object has role info
        if (!existing.getTeacherId().equals(teacher.getId()) && !"ADMIN".equals(teacher.getRole())) {
            return Result.error("无权修改此课程");
        }

        if (StringUtils.hasText(course.getName())) existing.setName(course.getName());
        if (StringUtils.hasText(course.getDescription())) existing.setDescription(course.getDescription());
        // Code usually shouldn't be changed easily or needs unique check again
        
        this.updateById(existing);
        return Result.success("课程更新成功");
    }

    @Override
    public Result<List<Course>> listCourses(String keyword, Long teacherId) {
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Course::getName, keyword)
                                             .or()
                                             .like(Course::getCode, keyword));
        }
        if (teacherId != null) {
            queryWrapper.eq(Course::getTeacherId, teacherId);
        }
        queryWrapper.orderByDesc(Course::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result enrollStudent(Long courseId, Long studentId) {
        // Check if already enrolled
        LambdaQueryWrapper<CourseEnrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseEnrollment::getCourseId, courseId)
                    .eq(CourseEnrollment::getStudentId, studentId);
        if (courseEnrollmentMapper.selectCount(queryWrapper) > 0) {
            return Result.error("学生已选修该课程");
        }

        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setCourseId(courseId);
        enrollment.setStudentId(studentId);
        enrollment.setEnrolledAt(LocalDateTime.now());
        courseEnrollmentMapper.insert(enrollment);
        return Result.success("选课成功");
    }

    @Override
    public Result unenrollStudent(Long courseId, Long studentId) {
        LambdaQueryWrapper<CourseEnrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseEnrollment::getCourseId, courseId)
                    .eq(CourseEnrollment::getStudentId, studentId);
        courseEnrollmentMapper.delete(queryWrapper);
        return Result.success("退选成功");
    }

    @Override
    public Result<List<User>> getEnrolledStudents(Long courseId) {
        LambdaQueryWrapper<CourseEnrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseEnrollment::getCourseId, courseId);
        List<CourseEnrollment> enrollments = courseEnrollmentMapper.selectList(queryWrapper);
        
        if (enrollments.isEmpty()) {
            return Result.success(List.of());
        }
        
        List<Long> studentIds = enrollments.stream()
                                           .map(CourseEnrollment::getStudentId)
                                           .collect(Collectors.toList());
        
        List<User> students = userMapper.selectBatchIds(studentIds);
        // Mask passwords
        students.forEach(s -> s.setPassword(null));
        return Result.success(students);
    }

    @Override
    public Result<List<Course>> getStudentCourses(Long studentId) {
        LambdaQueryWrapper<CourseEnrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseEnrollment::getStudentId, studentId);
        List<CourseEnrollment> enrollments = courseEnrollmentMapper.selectList(queryWrapper);
        
        if (enrollments.isEmpty()) {
            return Result.success(List.of());
        }
        
        List<Long> courseIds = enrollments.stream()
                                          .map(CourseEnrollment::getCourseId)
                                          .collect(Collectors.toList());
        
        return Result.success(this.listByIds(courseIds));
    }

    @Override
    public boolean isStudentEnrolled(Long courseId, Long studentId) {
        LambdaQueryWrapper<CourseEnrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseEnrollment::getCourseId, courseId)
                    .eq(CourseEnrollment::getStudentId, studentId);
        return courseEnrollmentMapper.selectCount(queryWrapper) > 0;
    }
}
