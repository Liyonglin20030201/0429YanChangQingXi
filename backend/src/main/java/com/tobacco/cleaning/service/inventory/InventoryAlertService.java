package com.tobacco.cleaning.service.inventory;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import com.tobacco.cleaning.entity.inventory.InventoryItem;

import java.util.List;

public interface InventoryAlertService extends IService<InventoryAlert> {
    
    Page<InventoryAlert> pageQuery(PageQuery pageQuery, InventoryAlert query);
    
    InventoryAlert createLowStockAlert(InventoryItem item);
    
    InventoryAlert createOverStockAlert(InventoryItem item);
    
    boolean handleAlert(Long alertId, Long handlerId, String handleRemark);
    
    List<InventoryAlert> getUnhandledAlerts();
    
    long countUnhandledAlerts();
    
    void checkAndSendAlerts();
    
    void checkItemAndGenerateAlert(InventoryItem item);
}
