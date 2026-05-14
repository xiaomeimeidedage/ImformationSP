package com.campus.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role; // STUDENT, TEACHER, ADMIN
    private String avatar;
    private LocalDateTime createTime;
    
    // Fields not in database yet, ignore them or remove if not needed
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private LocalDateTime updateTime;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Integer status;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String email;
}
