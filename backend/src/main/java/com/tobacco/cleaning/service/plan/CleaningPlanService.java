package com.tobacco.cleaning.service.plan;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.plan.CleaningPlan;

public interface CleaningPlanService extends IService<CleaningPlan> {
    
    Page<CleaningPlan> pageQuery(PageQuery pageQuery, CleaningPlan query);
    
    boolean updateStatus(Long id, Integer status);
    
    void generateTasks();
}
