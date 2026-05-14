package com.campus.vo;

import lombok.Data;

@Data
public class MemberVO {
    private Long userId;
    private String username;
    private String realName;
    private String avatar;
    private String role; // LEADER, MEMBER
}
