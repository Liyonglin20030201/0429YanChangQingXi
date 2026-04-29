package com.tobacco.cleaning.service.inventory;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inventory.InventoryItem;

import java.util.List;

public interface InventoryItemService extends IService<InventoryItem> {
    
    Page<InventoryItem> pageQuery(PageQuery pageQuery, InventoryItem query);
    
    boolean stockIn(Long itemId, Integer quantity, String remark);
    
    boolean stockOut(Long itemId, Integer quantity, String remark, Long relatedTaskId);
    
    List<InventoryItem> getLowStockItems();
    
    void checkLowStockAndGenerateAlert();
}
