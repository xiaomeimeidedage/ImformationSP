package com.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.entity.ProjectApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectApplicationMapper extends BaseMapper<ProjectApplication> {
    
    @Select("SELECT pa.*, p.name as project_name, u.username, u.real_name " +
            "FROM project_application pa " +
            "JOIN project p ON pa.project_id = p.id " +
            "JOIN user u ON pa.user_id = u.id " +
            "WHERE p.creator_id = #{userId} AND pa.status = 'PENDING'")
    List<Map<String, Object>> selectPendingApplicationsByCreator(@Param("userId") Long userId);

    @Select("SELECT pa.*, p.name as project_name " +
            "FROM project_application pa " +
            "JOIN project p ON pa.project_id = p.id " +
            "WHERE pa.user_id = #{userId} ORDER BY pa.create_time DESC")
    List<Map<String, Object>> selectMyApplications(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) " +
            "FROM project_application pa " +
            "JOIN project p ON pa.project_id = p.id " +
            "WHERE p.creator_id = #{userId} AND pa.status = 'PENDING'")
    Long countPendingByCreator(@Param("userId") Long userId);
}
