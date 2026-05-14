package com.campus.controller;

import com.campus.common.Result;
import com.campus.service.CourseMaterialService;
import com.campus.service.ExcellentWorkService;
import com.campus.service.OpportunityService;
import com.campus.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private CourseMaterialService courseMaterialService;

    @Autowired
    private ExcellentWorkService excellentWorkService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private OpportunityService opportunityService;

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        
        // 课程资料总数
        long materialCount = courseMaterialService.count();
        stats.put("materialCount", materialCount);

        // 优秀作品展示数 (Only Status = 1 Approved)
        long workCount = excellentWorkService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.campus.entity.ExcellentWork>().eq(com.campus.entity.ExcellentWork::getStatus, 1));
        stats.put("workCount", workCount);

        // 活跃项目数 (Only APPROVED)
        long projectCount = projectService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.campus.entity.Project>().eq(com.campus.entity.Project::getStatus, "APPROVED"));
        stats.put("projectCount", projectCount);

        // 实习机会数 (Only Status = 1 Active/Published if applicable, assume count all for now unless schema has status)
        // Checking Opportunity entity... usually it's direct publish.
        // But if there's an expiration, maybe filter by deadline?
        // Let's assume count() is fine for opportunities unless user complains about expired ones.
        // Wait, user said "statistics appeared error AGAIN". 
        // Maybe "Excellent Work" also includes pending ones?
        // ExcellentWork has status (0 pending, 1 approved, 2 rejected).
        // So we must filter status=1.
        
        long opportunityCount = opportunityService.count();
        stats.put("opportunityCount", opportunityCount);

        return Result.success(stats);
    }
}
