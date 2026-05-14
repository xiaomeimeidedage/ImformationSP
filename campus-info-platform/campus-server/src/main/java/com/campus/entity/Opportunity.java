package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("opportunity")
public class Opportunity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String type; // INTERNSHIP, COMPETITION
    private String organizer; // 公司或主办方
    private String description;
    private String location; // 实习地点
    private String requirements; // 要求
    private String link; // 详情链接
    private LocalDate deadline;
    private Long publisherId;
    private LocalDateTime createTime;
}
