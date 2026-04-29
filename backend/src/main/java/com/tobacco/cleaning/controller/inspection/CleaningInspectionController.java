package com.tobacco.cleaning.controller.inspection;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.service.inspection.CleaningInspectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Api(tags = "清洗质量检验")
@RestController
@RequestMapping("/inspection")
@RequiredArgsConstructor
public class CleaningInspectionController {

    private final CleaningInspectionService cleaningInspectionService;

    @ApiOperation("分页查询检验记录列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('inspection:record:view')")
    public Result<Page<CleaningInspection>> page(PageQuery pageQuery, CleaningInspection query) {
        Page<CleaningInspection> page = cleaningInspectionService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取检验记录详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('inspection:record:view')")
    public Result<CleaningInspection> getById(@PathVariable Long id) {
        CleaningInspection inspection = cleaningInspectionService.getById(id);
        return Result.success(inspection);
    }

    @ApiOperation("新增检验记录")
    @PostMapping
    @PreAuthorize("hasAuthority('inspection:record:add')")
    public Result<Boolean> add(@RequestBody CleaningInspection inspection) {
        boolean success = cleaningInspectionService.save(inspection);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改检验记录")
    @PutMapping
    @PreAuthorize("hasAuthority('inspection:record:edit')")
    public Result<Boolean> update(@RequestBody CleaningInspection inspection) {
        boolean success = cleaningInspectionService.updateById(inspection);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除检验记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('inspection:record:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = cleaningInspectionService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("计算设备合格率")
    @GetMapping("/pass-rate/{deviceId}")
    @PreAuthorize("hasAuthority('inspection:record:view')")
    public Result<BigDecimal> getPassRate(@PathVariable Long deviceId, 
                                          @RequestParam(defaultValue = "30") Integer days) {
        BigDecimal passRate = cleaningInspectionService.calculatePassRate(deviceId, days);
        return Result.success(passRate);
    }
}
