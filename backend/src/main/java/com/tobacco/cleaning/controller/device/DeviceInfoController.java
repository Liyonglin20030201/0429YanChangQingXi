package com.tobacco.cleaning.controller.device;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.device.DeviceInfo;
import com.tobacco.cleaning.service.device.DeviceInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "设备信息管理")
@RestController
@RequestMapping("/device/info")
@RequiredArgsConstructor
public class DeviceInfoController {

    private final DeviceInfoService deviceInfoService;

    @ApiOperation("分页查询设备列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('device:info:view')")
    public Result<Page<DeviceInfo>> page(PageQuery pageQuery, DeviceInfo query) {
        Page<DeviceInfo> page = deviceInfoService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取设备详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('device:info:view')")
    public Result<DeviceInfo> getById(@PathVariable Long id) {
        DeviceInfo device = deviceInfoService.getById(id);
        return Result.success(device);
    }

    @ApiOperation("新增设备")
    @PostMapping
    @PreAuthorize("hasAuthority('device:info:add')")
    public Result<Boolean> add(@RequestBody DeviceInfo deviceInfo) {
        boolean success = deviceInfoService.save(deviceInfo);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改设备")
    @PutMapping
    @PreAuthorize("hasAuthority('device:info:edit')")
    public Result<Boolean> update(@RequestBody DeviceInfo deviceInfo) {
        boolean success = deviceInfoService.updateById(deviceInfo);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除设备")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('device:info:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = deviceInfoService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("批量删除设备")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('device:info:delete')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = deviceInfoService.removeByIds(ids);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("更新设备状态")
    @PutMapping("/status/{id}/{status}")
    @PreAuthorize("hasAuthority('device:info:edit')")
    public Result<Boolean> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        boolean success = deviceInfoService.updateStatus(id, status);
        return success ? Result.success("状态更新成功", true) : Result.error("状态更新失败");
    }

    @ApiOperation("获取设备统计")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('device:info:view')")
    public Result<long[]> getStatistics() {
        long total = deviceInfoService.count();
        long running = deviceInfoService.countByStatus(1);
        long maintenance = deviceInfoService.countByStatus(2);
        long needCleaning = deviceInfoService.countByStatus(3);
        long[] stats = {total, running, maintenance, needCleaning};
        return Result.success(stats);
    }
}
