package com.campus.vo;

import com.campus.entity.Project;
import com.campus.entity.ProjectTask;
import lombok.Data;
import java.util.List;

@Data
public class ProjectDetailVO extends Project {
    private List<MemberVO> members;
    private List<ProjectTask> tasks;
    private String myRole;
}
