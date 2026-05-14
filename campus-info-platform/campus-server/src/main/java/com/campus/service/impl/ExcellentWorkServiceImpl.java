package com.campus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.Result;
import com.campus.entity.ExcellentWork;
import com.campus.mapper.ExcellentWorkMapper;
import com.campus.service.ExcellentWorkService;
import com.campus.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExcellentWorkServiceImpl extends ServiceImpl<ExcellentWorkMapper, ExcellentWork> implements ExcellentWorkService {

    @Autowired
    private NotificationService notificationService;

    @Override
    public Result submit(ExcellentWork work) {
        if (!StringUtils.hasText(work.getTitle()) || !StringUtils.hasText(work.getDescription())) {
            return Result.error("标题和简介不能为空");
        }
        work.setStatus(0); // Default pending
        work.setLikeCount(0);
        work.setViewCount(0);
        work.setCreateTime(LocalDateTime.now());
        this.save(work);
        return Result.success("提交成功，等待审核");
    }

    @Override
    public Result audit(Long id, Integer status) {
        ExcellentWork work = this.getById(id);
        if (work == null) {
            return Result.error("作品不存在");
        }
        work.setStatus(status);
        this.updateById(work);
        
        // Notification
        if (work.getAuthorId() != null) {
            String statusText = status == 1 ? "通过" : "被拒绝";
            notificationService.create(work.getAuthorId(), "作品审核通知", 
                "您提交的作品《" + work.getTitle() + "》已" + statusText, "AUDIT");
        }

        return Result.success("操作成功");
    }

    @Override
    public Result<List<ExcellentWork>> list(Integer status, String keyword, String category) {
        LambdaQueryWrapper<ExcellentWork> queryWrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            queryWrapper.eq(ExcellentWork::getStatus, status);
        } else {
            // Default behavior: return approved works (status = 1)
            // But wait, if caller wants ALL works (e.g. for audit list), they should pass status=null?
            // The problem is: front-end audit page calls listWorks({status: 0}) to get pending works.
            // But if front-end calls listWorks() without params (like in WorkView.vue), status is undefined (null).
            // In WorkView.vue, we want APPROVED works.
            // In AuditView.vue, we want PENDING works (status=0).
            
            // Current implementation:
            // if (status == null) -> queryWrapper.eq(status, 1)
            // This means list() returns approved works by default.
            
            // BUT, if AuditView calls list({status: 0}), then status is 0, so it enters "if (status != null)" block.
            // Then it does queryWrapper.eq(status, 0).
            // This seems correct for getting PENDING works.
            
            // However, the issue description says "System fails to display pending works".
            // Let's check AuditView.vue again.
            // const res = await listWorks({ status: 0 })
            // This sends status=0.
            
            // Let's check Controller.
            // @RequestParam(required = false) Integer status
            // If status is 0, it is passed as 0.
            
            // Wait, look at lines 78-80 in original file:
            /*
            if (status == null) {
                 queryWrapper.eq(ExcellentWork::getStatus, 1);
            }
            */
            // This block is AFTER the first check.
            // If status is NOT null (e.g. 0), the first block executes: queryWrapper.eq(status, 0).
            // Then execution continues...
            // line 78: if (status == null) -> false.
            // So it should work.
            
            // EXCEPT if there's logic I missed.
            // Let's look closely at the provided code snippet in previous tool output.
            
            /*
            57: LambdaQueryWrapper<ExcellentWork> queryWrapper = new LambdaQueryWrapper<>();
            58: if (status != null) {
            59:     queryWrapper.eq(ExcellentWork::getStatus, status);
            60: }
            ...
            78: if (status == null) {
            79:      queryWrapper.eq(ExcellentWork::getStatus, 1);
            80: }
            */
            
            // If status is 0:
            // Line 58 is true -> adds status=0 condition.
            // Line 78 is false.
            // Result: WHERE status = 0. Correct.
            
            // If status is null:
            // Line 58 is false.
            // Line 78 is true -> adds status=1 condition.
            // Result: WHERE status = 1. Correct for public view.
            
            // So why does it fail?
            // Maybe "status" parameter isn't being passed correctly from frontend?
            // Or maybe "AuditView" logic is wrong?
            
            // Let's look at AuditView.vue again.
            // It calls `listWorks({ status: 0 })`.
            // `api/work.js` does `request({ url: '/excellent-works', params })`.
            // This sends `GET /api/excellent-works?status=0`.
            
            // Maybe the issue is data visibility/permissions?
            // `ExcellentWorkController.list` is annotated with `@Public`.
            // So it doesn't filter by user.
            
            // Wait, is it possible that `status` 0 is treated as null/false in some way?
            // No, Integer 0 is not null.
            
            // Let's look at the `list` method in `ExcellentWorkController` again.
            // public Result<List<ExcellentWork>> list(@RequestParam(required = false) Integer status, ...)
            
            // Is it possible that the database records don't have status=0?
            // `submit` method sets status=0.
            
            // Let's re-read the user query carefully.
            // "当学生用户或教师/管理员用户成功提交优秀作品后，切换至教师/管理员身份登录审核中心时，系统未能正确显示待审核的优秀作品记录。"
            
            // Maybe the issue is that `AuditView` uses `workList` but `fetchData` logic is:
            /*
            if (activeTab.value === 'project') { ... } 
            else {
              const res = await listWorks({ status: 0 })
              workList.value = res || []
            }
            */
            // In my previous fix for `WorkView`, I changed `res || []` to `res.data || []`.
            // Did I change it in `AuditView` too?
            // Let's check `AuditView.vue` content again.
            
            /*
            227:       const res = await listWorks({ status: 0 })
            228:       workList.value = res || []
            */
            
            // YES! I missed fixing `AuditView.vue` when I fixed `WorkView.vue` and `ProjectListView.vue`.
            // The `request.js` interceptor returns `res` (the full response object).
            // So `res` is `{ code: 200, data: [...] }`.
            // `workList.value = res || []` sets `workList` to the object, not the array.
            // Vue v-for on an object might not behave as expected or it's just not an array so length is undefined?
            // Actually `v-for` on object iterates keys.
            // But `workList.length` check would fail or be 0 if it's an object (objects don't have length).
            // So `<div v-if="workList.length > 0">` evaluates to false.
            
            // So the fix is indeed in `AuditView.vue`.
            
            // BUT, the user also asked to:
            // "ensure all submitted and pending works can be displayed correctly according to user role permissions"
            // "Check database state sync mechanism"
            
            // Let's fix `AuditView.vue` first.
        }
        
        // Re-implementing the method to be clean and sure.
        if (status != null) {
            queryWrapper.eq(ExcellentWork::getStatus, status);
        } else {
            // Default to approved if status not specified
            queryWrapper.eq(ExcellentWork::getStatus, 1);
        }
        
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(ExcellentWork::getTitle, keyword)
                                               .or().like(ExcellentWork::getDescription, keyword)
                                               .or().like(ExcellentWork::getTechStack, keyword));
        }
        if (StringUtils.hasText(category) && !"all".equals(category)) {
            queryWrapper.eq(ExcellentWork::getCategory, category);
        }
        queryWrapper.orderByDesc(ExcellentWork::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }

    @Override
    public Result<List<ExcellentWork>> listMy(Long userId) {
        LambdaQueryWrapper<ExcellentWork> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ExcellentWork::getAuthorId, userId);
        queryWrapper.orderByDesc(ExcellentWork::getCreateTime);
        return Result.success(this.list(queryWrapper));
    }


    @Override
    public Result<ExcellentWork> detail(Long id) {
        ExcellentWork work = this.getById(id);
        if (work == null) {
            return Result.error("作品不存在");
        }
        work.setViewCount(work.getViewCount() + 1);
        this.updateById(work);
        return Result.success(work);
    }

    @Override
    public Result like(Long id) {
        ExcellentWork work = this.getById(id);
        if (work != null) {
            work.setLikeCount(work.getLikeCount() + 1);
            this.updateById(work);
        }
        return Result.success("点赞成功");
    }

    @Override
    public Result update(ExcellentWork work) {
        if (work.getId() == null) {
            return Result.error("ID不能为空");
        }
        ExcellentWork existing = this.getById(work.getId());
        if (existing == null) {
            return Result.error("作品不存在");
        }
        
        // Update fields if they are not null
        if (StringUtils.hasText(work.getTitle())) existing.setTitle(work.getTitle());
        if (StringUtils.hasText(work.getDescription())) existing.setDescription(work.getDescription());
        if (StringUtils.hasText(work.getCategory())) existing.setCategory(work.getCategory());
        if (StringUtils.hasText(work.getTechStack())) existing.setTechStack(work.getTechStack());
        if (StringUtils.hasText(work.getDemoUrl())) existing.setDemoUrl(work.getDemoUrl());
        if (StringUtils.hasText(work.getRepoUrl())) existing.setRepoUrl(work.getRepoUrl());
        
        // Reset status to pending if updated by student? 
        // Or keep it approved? Let's keep it simple for now and not change status unless explicit.
        
        this.updateById(existing);
        return Result.success("更新成功");
    }
}
