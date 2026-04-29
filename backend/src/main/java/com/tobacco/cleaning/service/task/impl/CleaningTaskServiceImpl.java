package com.tobacco.cleaning.service.task.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.task.CleaningTask;
import com.tobacco.cleaning.mapper.task.CleaningTaskMapper;
import com.tobacco.cleaning.service.report.CleaningReportService;
import com.tobacco.cleaning.service.task.CleaningTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleaningTaskServiceImpl extends ServiceImpl<CleaningTaskMapper, CleaningTask> 
        implements CleaningTaskService {

    private final CleaningReportService cleaningReportService;

    @Override
    public Page<CleaningTask> pageQuery(PageQuery pageQuery, CleaningTask query) {
        Page<CleaningTask> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getTaskName()), CleaningTask::getTaskName, query.getTaskName())
               .eq(query.getDeviceId() != null, CleaningTask::getDeviceId, query.getDeviceId())
               .eq(query.getStatus() != null, CleaningTask::getStatus, query.getStatus())
               .eq(query.getCleaningType() != null, CleaningTask::getCleaningType, query.getCleaningType())
               .eq(query.getExecutorId() != null, CleaningTask::getExecutorId, query.getExecutorId())
               .orderByDesc(CleaningTask::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignTask(Long taskId, Long executorId, String executorName) {
        CleaningTask task = this.getById(taskId);
        if (task == null) {
            log.error("任务不存在, taskId={}", taskId);
            return false;
        }
        
        if (task.getStatus() != 0 && task.getStatus() != 1) {
            log.error("任务状态不允许派发, taskId={}, status={}", taskId, task.getStatus());
            return false;
        }

        task.setExecutorId(executorId);
        task.setExecutorName(executorName);
        task.setStatus(1);
        task.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(task);
        if (success) {
            log.info("任务派发成功, taskId={}, executorId={}", taskId, executorId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startTask(Long taskId) {
        CleaningTask task = this.getById(taskId);
        if (task == null) {
            log.error("任务不存在, taskId={}", taskId);
            return false;
        }
        
        if (task.getStatus() != 1) {
            log.error("任务状态不允许开始, taskId={}, status={}", taskId, task.getStatus());
            return false;
        }

        task.setStatus(2);
        task.setProgress(0);
        task.setActualStartTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(task);
        if (success) {
            log.info("任务开始执行, taskId={}", taskId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProgress(Long taskId, Integer progress) {
        CleaningTask task = this.getById(taskId);
        if (task == null) {
            log.error("任务不存在, taskId={}", taskId);
            return false;
        }
        
        if (task.getStatus() != 2) {
            log.error("任务状态不允许更新进度, taskId={}, status={}", taskId, task.getStatus());
            return false;
        }

        if (progress < 0 || progress > 100) {
            log.error("进度值无效, progress={}", progress);
            return false;
        }

        task.setProgress(progress);
        task.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(task);
        if (success) {
            log.info("任务进度更新, taskId={}, progress={}", taskId, progress);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTask(Long taskId) {
        CleaningTask task = this.getById(taskId);
        if (task == null) {
            log.error("任务不存在, taskId={}", taskId);
            return false;
        }
        
        if (task.getStatus() != 2) {
            log.error("任务状态不允许完成, taskId={}, status={}", taskId, task.getStatus());
            return false;
        }

        task.setStatus(3);
        task.setProgress(100);
        task.setActualEndTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        
        boolean success = this.updateById(task);
        if (success) {
            log.info("任务完成, taskId={}", taskId);
            asyncGenerateReport(taskId);
        }
        return success;
    }

    @Async
    public void asyncGenerateReport(Long taskId) {
        log.info("开始异步生成清洗报告, taskId={}", taskId);
        try {
            cleaningReportService.generateReport(taskId);
            log.info("异步生成清洗报告完成, taskId={}", taskId);
        } catch (Exception e) {
            log.error("异步生成清洗报告失败, taskId={}", taskId, e);
        }
    }

    @Override
    public long countByStatus(Integer status) {
        if (status == null) {
            return this.count();
        }
        return this.count(new LambdaQueryWrapper<CleaningTask>().eq(CleaningTask::getStatus, status));
    }
}
