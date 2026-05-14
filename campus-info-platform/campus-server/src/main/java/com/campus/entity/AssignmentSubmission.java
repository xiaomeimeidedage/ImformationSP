package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment_submission")
public class AssignmentSubmission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String content;
    private String status; // SUBMITTED, GRADED, LATE
    private Integer version;
    private LocalDateTime submittedAt;
    private Boolean deleted;
}
