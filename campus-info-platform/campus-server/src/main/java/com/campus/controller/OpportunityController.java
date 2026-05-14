package com.campus.controller;

import com.campus.common.Result;
import com.campus.entity.Opportunity;
import com.campus.service.OpportunityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    @Autowired
    private OpportunityService opportunityService;

    @PostMapping("/publish")
    public Result publish(@RequestBody Opportunity opportunity, HttpServletRequest request) {
        // Only teacher or admin can publish
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权发布");
        }
        
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        opportunity.setPublisherId(userId);
        return opportunityService.publish(opportunity);
    }

    @GetMapping
    public Result<List<Opportunity>> list(@RequestParam(required = false) String type,
                                          @RequestParam(required = false) String keyword) {
        return opportunityService.list(type, keyword);
    }

    @GetMapping("/{id}")
    public Result<Opportunity> detail(@PathVariable Long id) {
        return opportunityService.detail(id);
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        // Only teacher or admin
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权操作");
        }
        opportunityService.removeById(id);
        return Result.success("删除成功");
    }

    @PutMapping("/update")
    public Result update(@RequestBody Opportunity opportunity, HttpServletRequest request) {
        // Only teacher or admin
        Object roleObj = request.getAttribute("role");
        String role = roleObj != null ? roleObj.toString() : "";
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            return Result.error(403, "无权操作");
        }
        opportunityService.updateById(opportunity);
        return Result.success("更新成功");
    }
}
