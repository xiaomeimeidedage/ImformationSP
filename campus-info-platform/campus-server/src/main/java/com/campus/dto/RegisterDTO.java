package com.campus.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String confirmPassword;
    private String realName;
    private String email;
    private String role; // STUDENT, TEACHER
}
