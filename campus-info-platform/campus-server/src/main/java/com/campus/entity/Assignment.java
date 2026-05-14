package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private Long courseId;
    private LocalDateTime deadline;
    private String status; // PUBLISHED, DRAFT, ARCHIVED
    private Long createdBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean deleted;
}
