package com.tobacco.cleaning.controller.inventory;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.entity.inventory.InventoryItem;
import com.tobacco.cleaning.service.inventory.InventoryItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "库存物品管理")
@RestController
@RequestMapping("/inventory/item")
@RequiredArgsConstructor
public class InventoryItemController {

    private final InventoryItemService inventoryItemService;

    @ApiOperation("分页查询物品列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('inventory:item:view')")
    public Result<Page<InventoryItem>> page(PageQuery pageQuery, InventoryItem query) {
        Page<InventoryItem> page = inventoryItemService.pageQuery(pageQuery, query);
        return Result.success(page);
    }

    @ApiOperation("获取物品详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('inventory:item:view')")
    public Result<InventoryItem> getById(@PathVariable Long id) {
        InventoryItem item = inventoryItemService.getById(id);
        return Result.success(item);
    }

    @ApiOperation("新增物品")
    @PostMapping
    @PreAuthorize("hasAuthority('inventory:item:add')")
    public Result<Boolean> add(@RequestBody InventoryItem item) {
        boolean success = inventoryItemService.save(item);
        return success ? Result.success("新增成功", true) : Result.error("新增失败");
    }

    @ApiOperation("修改物品")
    @PutMapping
    @PreAuthorize("hasAuthority('inventory:item:edit')")
    public Result<Boolean> update(@RequestBody InventoryItem item) {
        boolean success = inventoryItemService.updateById(item);
        return success ? Result.success("修改成功", true) : Result.error("修改失败");
    }

    @ApiOperation("删除物品")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('inventory:item:delete')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = inventoryItemService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @ApiOperation("入库")
    @PostMapping("/stock-in/{itemId}/{quantity}")
    @PreAuthorize("hasAuthority('inventory:item:edit')")
    public Result<Boolean> stockIn(@PathVariable Long itemId, @PathVariable Integer quantity,
                                   @RequestParam(required = false) String remark) {
        boolean success = inventoryItemService.stockIn(itemId, quantity, remark);
        return success ? Result.success("入库成功", true) : Result.error("入库失败");
    }

    @ApiOperation("出库")
    @PostMapping("/stock-out/{itemId}/{quantity}")
    @PreAuthorize("hasAuthority('inventory:item:edit')")
    public Result<Boolean> stockOut(@PathVariable Long itemId, @PathVariable Integer quantity,
                                    @RequestParam(required = false) String remark,
                                    @RequestParam(required = false) Long relatedTaskId) {
        boolean success = inventoryItemService.stockOut(itemId, quantity, remark, relatedTaskId);
        return success ? Result.success("出库成功", true) : Result.error("出库失败");
    }

    @ApiOperation("获取低库存预警列表")
    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('inventory:alert:view')")
    public Result<List<InventoryItem>> getLowStockItems() {
        List<InventoryItem> items = inventoryItemService.getLowStockItems();
        return Result.success(items);
    }

    @ApiOperation("检查低库存并生成预警")
    @PostMapping("/check-low-stock")
    @PreAuthorize("hasAuthority('inventory:alert:edit')")
    public Result<Boolean> checkLowStockAndGenerateAlert() {
        inventoryItemService.checkLowStockAndGenerateAlert();
        return Result.success("检查完成", true);
    }
}
