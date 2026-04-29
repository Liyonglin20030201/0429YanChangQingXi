package com.tobacco.cleaning.controller.inventory;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import com.tobacco.cleaning.service.inventory.InventoryAlertService;
import com.tobacco.cleaning.util.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "库存预警管理")
@RestController
@RequestMapping("/inventory/alert")
@RequiredArgsConstructor
public class InventoryAlertController {

    private final InventoryAlertService inventoryAlertService;

    @ApiOperation("分页查询预警列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('inventory:alert:view')")
    public Result<Page<InventoryAlert>> page(PageQuery pageQuery, InventoryAlert query) {
        Page<InventoryAlert> page = inventoryAlertService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取预警详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('inventory:alert:view')")
    public Result<InventoryAlert> getById(@PathVariable Long id) {
        InventoryAlert alert = inventoryAlertService.getById(id);
        return Result.success(alert);
    }

    @ApiOperation("获取未处理的预警列表")
    @GetMapping("/unhandled")
    @PreAuthorize("hasAuthority('inventory:alert:view')")
    public Result<List<InventoryAlert>> getUnhandledAlerts() {
        List<InventoryAlert> alerts = inventoryAlertService.getUnhandledAlerts();
        return Result.success(alerts);
    }

    @ApiOperation("获取未处理预警数量")
    @GetMapping("/unhandled/count")
    @PreAuthorize("hasAuthority('inventory:alert:view')")
    public Result<Long> countUnhandledAlerts() {
        long count = inventoryAlertService.countUnhandledAlerts();
        return Result.success(count);
    }

    @ApiOperation("处理预警")
    @PutMapping("/handle/{alertId}")
    @PreAuthorize("hasAuthority('inventory:alert:edit')")
    public Result<Boolean> handleAlert(@PathVariable Long alertId, 
                                        @RequestParam(required = false) String handleRemark) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean success = inventoryAlertService.handleAlert(alertId, currentUserId, handleRemark);
        return success ? Result.success("处理成功", true) : Result.error("处理失败");
    }

    @ApiOperation("手动检查并生成预警")
    @PostMapping("/check")
    @PreAuthorize("hasAuthority('inventory:alert:edit')")
    public Result<Boolean> checkAndGenerateAlerts() {
        inventoryAlertService.checkAndSendAlerts();
        return Result.success("检查完成", true);
    }

    @ApiOperation("批量处理预警")
    @PutMapping("/handle/batch")
    @PreAuthorize("hasAuthority('inventory:alert:edit')")
    public Result<Integer> handleAlertsBatch(@RequestBody List<Long> alertIds,
                                              @RequestParam(required = false) String handleRemark) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        int count = 0;
        for (Long alertId : alertIds) {
            if (inventoryAlertService.handleAlert(alertId, currentUserId, handleRemark)) {
                count++;
            }
        }
        return Result.success("成功处理 " + count + " 条预警", count);
    }
}
