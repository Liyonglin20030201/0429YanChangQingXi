package com.tobacco.cleaning.config;

import com.tobacco.cleaning.service.inventory.InventoryAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class ScheduledTaskConfig {

    private final InventoryAlertService inventoryAlertService;

    @Scheduled(cron = "0 0 8,12,18 * * ?")
    public void checkInventoryAlert() {
        log.info("【定时任务】开始执行库存预警检查...");
        try {
            inventoryAlertService.checkAndSendAlerts();
            log.info("【定时任务】库存预警检查完成");
        } catch (Exception e) {
            log.error("【定时任务】库存预警检查执行失败", e);
        }
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkLowStockItems() {
        log.info("【定时任务】开始执行低库存物品检查...");
        try {
            inventoryAlertService.checkAndSendAlerts();
            log.info("【定时任务】低库存物品检查完成");
        } catch (Exception e) {
            log.error("【定时任务】低库存物品检查执行失败", e);
        }
    }
}
