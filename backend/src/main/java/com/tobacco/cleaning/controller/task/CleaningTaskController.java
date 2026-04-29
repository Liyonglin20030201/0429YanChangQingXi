package com.tobacco.cleaning.controller.task;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.task.CleaningTask;
import com.tobacco.cleaning.service.task.CleaningTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "清洗任务管理")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class CleaningTaskController {

    private final CleaningTaskService cleaningTaskService;

    @ApiOperation("分页查询任务列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('task:list:view')")
    public Result<Page<CleaningTask>> page(PageQuery pageQuery, CleaningTask query) {
        Page<CleaningTask> page = cleaningTaskService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取任务详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('task:list:view')")
    public Result<CleaningTask> getById(@PathVariable Long id) {
        CleaningTask task = cleaningTaskService.getById(id);
        return Result.success(task);
    }

    @ApiOperation("新增临时任务")
    @PostMapping
    @PreAuthorize("hasAuthority('task:list:add')")
    public Result<Boolean> add(@RequestBody CleaningTask task) {
        task.setTaskType(2);
        task.setStatus(0);
        task.setProgress(0);
        boolean success = cleaningTaskService.save(task);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改任务")
    @PutMapping
    @PreAuthorize("hasAuthority('task:list:edit')")
    public Result<Boolean> update(@RequestBody CleaningTask task) {
        boolean success = cleaningTaskService.updateById(task);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除任务")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('task:list:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = cleaningTaskService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("派发任务")
    @PutMapping("/assign/{taskId}/{executorId}")
    @PreAuthorize("hasAuthority('task:list:edit')")
    public Result<Boolean> assignTask(@PathVariable Long taskId, @PathVariable Long executorId, 
                                      @RequestParam(required = false) String executorName) {
        boolean success = cleaningTaskService.assignTask(taskId, executorId, executorName);
        return success ? Result.success("任务派发成功", true) : Result.error("任务派发失败");
    }

    @ApiOperation("开始执行任务")
    @PutMapping("/start/{taskId}")
    @PreAuthorize("hasAuthority('task:execute:edit')")
    public Result<Boolean> startTask(@PathVariable Long taskId) {
        boolean success = cleaningTaskService.startTask(taskId);
        return success ? Result.success("任务开始", true) : Result.error("操作失败");
    }

    @ApiOperation("更新任务进度")
    @PutMapping("/progress/{taskId}/{progress}")
    @PreAuthorize("hasAuthority('task:execute:edit')")
    public Result<Boolean> updateProgress(@PathVariable Long taskId, @PathVariable Integer progress) {
        boolean success = cleaningTaskService.updateProgress(taskId, progress);
        return success ? Result.success("进度更新成功", true) : Result.error("进度更新失败");
    }

    @ApiOperation("完成任务")
    @PutMapping("/complete/{taskId}")
    @PreAuthorize("hasAuthority('task:execute:edit')")
    public Result<Boolean> completeTask(@PathVariable Long taskId) {
        boolean success = cleaningTaskService.completeTask(taskId);
        return success ? Result.success("任务完成", true) : Result.error("操作失败");
    }

    @ApiOperation("获取任务统计")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('task:list:view')")
    public Result<long[]> getStatistics() {
        long total = cleaningTaskService.count();
        long pending = cleaningTaskService.countByStatus(0);
        long executing = cleaningTaskService.countByStatus(2);
        long completed = cleaningTaskService.countByStatus(3);
        long[] stats = {total, pending, executing, completed};
        return Result.success(stats);
    }
}
