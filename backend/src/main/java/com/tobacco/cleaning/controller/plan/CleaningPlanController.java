package com.tobacco.cleaning.controller.plan;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.plan.CleaningPlan;
import com.tobacco.cleaning.service.plan.CleaningPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "清洗计划管理")
@RestController
@RequestMapping("/plan")
@RequiredArgsConstructor
public class CleaningPlanController {

    private final CleaningPlanService cleaningPlanService;

    @ApiOperation("分页查询清洗计划列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('plan:list:view')")
    public Result<Page<CleaningPlan>> page(PageQuery pageQuery, CleaningPlan query) {
        Page<CleaningPlan> page = cleaningPlanService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取清洗计划详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('plan:list:view')")
    public Result<CleaningPlan> getById(@PathVariable Long id) {
        CleaningPlan plan = cleaningPlanService.getById(id);
        return Result.success(plan);
    }

    @ApiOperation("新增清洗计划")
    @PostMapping
    @PreAuthorize("hasAuthority('plan:list:add')")
    public Result<Boolean> add(@RequestBody CleaningPlan plan) {
        boolean success = cleaningPlanService.save(plan);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改清洗计划")
    @PutMapping
    @PreAuthorize("hasAuthority('plan:list:edit')")
    public Result<Boolean> update(@RequestBody CleaningPlan plan) {
        boolean success = cleaningPlanService.updateById(plan);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除清洗计划")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('plan:list:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = cleaningPlanService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("批量删除清洗计划")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('plan:list:delete')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = cleaningPlanService.removeByIds(ids);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("更新计划状态")
    @PutMapping("/status/{id}/{status}")
    @PreAuthorize("hasAuthority('plan:list:edit')")
    public Result<Boolean> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        boolean success = cleaningPlanService.updateStatus(id, status);
        return success ? Result.success("状态更新成功", true) : Result.error("状态更新失败");
    }

    @ApiOperation("手动生成任务")
    @PostMapping("/generate-tasks")
    @PreAuthorize("hasAuthority('plan:list:edit')")
    public Result<Boolean> generateTasks() {
        cleaningPlanService.generateTasks();
        return Result.success("任务生成成功", true);
    }
}
