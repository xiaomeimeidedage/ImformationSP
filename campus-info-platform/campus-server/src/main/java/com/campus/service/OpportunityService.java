package com.campus.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.Result;
import com.campus.entity.Opportunity;

import java.util.List;

public interface OpportunityService extends IService<Opportunity> {
    Result publish(Opportunity opportunity);
    Result<List<Opportunity>> list(String type, String keyword);
    Result<Opportunity> detail(Long id);
}
