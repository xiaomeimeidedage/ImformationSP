package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.Opportunity;
import com.campus.mapper.OpportunityMapper;
import com.campus.service.OpportunityService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OpportunityServiceImpl extends ServiceImpl<OpportunityMapper, Opportunity> implements OpportunityService {

    @Scheduled(cron = "0 0 0 * * ?") // 每天凌晨执行
    public void removeExpired() {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<Opportunity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(Opportunity::getDeadline, today);
        this.remove(queryWrapper);
        System.out.println("已自动清理过期竞赛/实习信息 - " + LocalDateTime.now());
    }

    @Override
    public Result publish(Opportunity opportunity) {
        if (!StringUtils.hasText(opportunity.getTitle()) || !StringUtils.hasText(opportunity.getType())) {
            return Result.error("标题和类型不能为空");
        }
        opportunity.setCreateTime(LocalDateTime.now());
        this.save(opportunity);
        return Result.success("发布成功");
    }

    @Override
    public Result<List<Opportunity>> list(String type, String keyword) {
        LambdaQueryWrapper<Opportunity> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(type)) {
            queryWrapper.eq(Opportunity::getType, type);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Opportunity::getTitle, keyword).or().like(Opportunity::getOrganizer, keyword));
        }
        queryWrapper.orderByDesc(Opportunity::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result<Opportunity> detail(Long id) {
        Opportunity opp = this.getById(id);
        if (opp == null) {
            return Result.error("信息不存在");
        }
        return Result.success(opp);
    }
}
