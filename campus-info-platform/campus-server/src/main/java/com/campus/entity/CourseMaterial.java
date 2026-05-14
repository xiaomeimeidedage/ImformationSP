package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("course_material")
public class CourseMaterial {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String courseName;
    private Long teacherId;
    private String semester;
    private String description;
    
    // Database uses 'file_path' but entity used 'fileUrl'
    @com.baomidou.mybatisplus.annotation.TableField("file_path")
    private String fileUrl;
    
    private Integer downloadCount;
    private LocalDateTime createTime;
}
