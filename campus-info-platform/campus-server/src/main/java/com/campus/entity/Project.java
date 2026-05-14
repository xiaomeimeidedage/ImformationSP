package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("project")
public class Project {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private String courseName;
    private Long creatorId;
    private String inviteCode;
    private LocalDate endDate;
    private LocalDateTime createTime;
    @TableLogic
    private Boolean deleted;

    // Audit fields
    private String status; // PENDING, APPROVED, REJECTED
    private String auditComment;
    private LocalDateTime auditTime;
    private Long auditorId;
}
