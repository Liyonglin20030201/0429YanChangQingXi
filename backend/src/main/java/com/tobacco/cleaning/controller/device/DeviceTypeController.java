package com.tobacco.cleaning.controller.device;

import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.device.DeviceType;
import com.tobacco.cleaning.service.device.DeviceTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "设备类型管理")
@RestController
@RequestMapping("/device/type")
@RequiredArgsConstructor
public class DeviceTypeController {

    private final DeviceTypeService deviceTypeService;

    @ApiOperation("获取所有设备类型")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('device:type:view')")
    public Result<List<DeviceType>> list() {
        List<DeviceType> list = deviceTypeService.listAll();
        return Result.success(list);
    }

    @ApiOperation("获取设备类型详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('device:type:view')")
    public Result<DeviceType> getById(@PathVariable Long id) {
        DeviceType deviceType = deviceTypeService.getById(id);
        return Result.success(deviceType);
    }

    @ApiOperation("新增设备类型")
    @PostMapping
    @PreAuthorize("hasAuthority('device:type:add')")
    public Result<Boolean> add(@RequestBody DeviceType deviceType) {
        boolean success = deviceTypeService.save(deviceType);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改设备类型")
    @PutMapping
    @PreAuthorize("hasAuthority('device:type:edit')")
    public Result<Boolean> update(@RequestBody DeviceType deviceType) {
        boolean success = deviceTypeService.updateById(deviceType);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除设备类型")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('device:type:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = deviceTypeService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }
}
