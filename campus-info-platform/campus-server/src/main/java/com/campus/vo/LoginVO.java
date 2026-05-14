package com.campus.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private Long id;
    private String username;
    private String role;
    private String realName;
    private String avatar;
}
