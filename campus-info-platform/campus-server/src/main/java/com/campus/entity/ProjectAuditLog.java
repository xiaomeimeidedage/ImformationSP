package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project_audit_log")
public class ProjectAuditLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long projectId;
    private String oldStatus;
    private String newStatus;
    private Long operatorId;
    private String comment;
    private LocalDateTime createTime;
}
