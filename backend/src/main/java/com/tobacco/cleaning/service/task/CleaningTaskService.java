package com.tobacco.cleaning.service.task;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.task.CleaningTask;

public interface CleaningTaskService extends IService<CleaningTask> {
    
    Page<CleaningTask> pageQuery(PageQuery pageQuery, CleaningTask query);
    
    boolean assignTask(Long taskId, Long executorId, String executorName);
    
    boolean startTask(Long taskId);
    
    boolean updateProgress(Long taskId, Integer progress);
    
    boolean completeTask(Long taskId);
    
    long countByStatus(Integer status);
}
