package com.campus.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjectVO {
    private Long id;
    private String name;
    private String description;
    private String courseName;
    private LocalDate endDate;
    private String myRole;
}
