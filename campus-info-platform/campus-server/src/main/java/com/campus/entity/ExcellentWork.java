package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("excellent_work")
public class ExcellentWork {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private String techStack;
    private String demoUrl; // 成果截图/演示视频链接
    private String repoUrl; // 源码/Git地址
    private String category; // 作品分类: thesis, homework, contest
    private Long authorId;
    private String authorName; // 冗余字段方便查询
    private Integer status; // 0: 待审核, 1: 已展示, 2: 已拒绝
    private Integer likeCount;
    private Integer viewCount;
    private LocalDateTime createTime;
}
