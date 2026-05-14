package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("assignment_file")
public class AssignmentFile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long entityId;
    private String entityType; // ASSIGNMENT, SUBMISSION
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private LocalDateTime uploadTime;
}
