package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("academic_resource")
public class AcademicResource {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String url;
    private String category; // 学术数据库, 技术社区, 行业智库
    private String description;
    private Long submitterId;
    private Integer status; // 0: 待审核, 1: 已发布, 2: 已拒绝
    private LocalDateTime createTime;
}
