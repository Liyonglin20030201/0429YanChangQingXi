package com.tobacco.cleaning.service.inventory.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import com.tobacco.cleaning.entity.inventory.InventoryItem;
import com.tobacco.cleaning.mapper.inventory.InventoryAlertMapper;
import com.tobacco.cleaning.service.inventory.InventoryAlertService;
import com.tobacco.cleaning.service.message.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryAlertServiceImpl extends ServiceImpl<InventoryAlertMapper, InventoryAlert> 
        implements InventoryAlertService {

    private final MessageService messageService;

    private static final int ALERT_COOLDOWN_HOURS = 24;

    @Override
    public Page<InventoryAlert> pageQuery(PageQuery pageQuery, InventoryAlert query) {
        Page<InventoryAlert> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<InventoryAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getItemId() != null, InventoryAlert::getItemId, query.getItemId())
               .eq(query.getAlertType() != null, InventoryAlert::getAlertType, query.getAlertType())
               .eq(query.getIsHandled() != null, InventoryAlert::getIsHandled, query.getIsHandled())
               .orderByDesc(InventoryAlert::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAlert createLowStockAlert(InventoryItem item) {
        if (item == null || item.getCurrentQuantity() == null || item.getMinQuantity() == null) {
            return null;
        }

        if (item.getCurrentQuantity() > item.getMinQuantity()) {
            log.debug("物品 {} 库存充足，无需生成低库存预警", item.getItemName());
            return null;
        }

        if (hasRecentUnhandledAlert(item.getId(), InventoryAlert.ALERT_TYPE_LOW_STOCK)) {
            log.info("物品 {} 已有未处理的低库存预警，且在冷却期内，跳过", item.getItemName());
            return null;
        }

        InventoryAlert alert = buildAlert(item, InventoryAlert.ALERT_TYPE_LOW_STOCK);
        
        this.save(alert);
        log.info("已创建低库存预警: 物品={}, 当前库存={}, 阈值={}", 
                item.getItemName(), item.getCurrentQuantity(), item.getMinQuantity());

        messageService.sendLowStockAlert(alert);
        log.info("已发送低库存预警通知: 物品={}", item.getItemName());

        return alert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryAlert createOverStockAlert(InventoryItem item) {
        if (item == null || item.getCurrentQuantity() == null || item.getMaxQuantity() == null) {
            return null;
        }

        if (item.getCurrentQuantity() <= item.getMaxQuantity()) {
            log.debug("物品 {} 库存未超过上限，无需生成过剩预警", item.getItemName());
            return null;
        }

        if (hasRecentUnhandledAlert(item.getId(), InventoryAlert.ALERT_TYPE_OVER_STOCK)) {
            log.info("物品 {} 已有未处理的过剩预警，且在冷却期内，跳过", item.getItemName());
            return null;
        }

        InventoryAlert alert = buildAlert(item, InventoryAlert.ALERT_TYPE_OVER_STOCK);
        
        this.save(alert);
        log.info("已创建库存过剩预警: 物品={}, 当前库存={}, 上限={}", 
                item.getItemName(), item.getCurrentQuantity(), item.getMaxQuantity());

        messageService.sendLowStockAlert(alert);

        return alert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlert(Long alertId, Long handlerId, String handleRemark) {
        InventoryAlert alert = this.getById(alertId);
        if (alert == null) {
            log.warn("预警记录不存在: alertId={}", alertId);
            return false;
        }

        if (alert.getIsHandled() != null && alert.getIsHandled() == InventoryAlert.HANDLED) {
            log.info("预警已处理: alertId={}", alertId);
            return true;
        }

        alert.setIsHandled(InventoryAlert.HANDLED);
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandlerId(handlerId);
        alert.setHandleRemark(handleRemark);

        boolean success = this.updateById(alert);
        log.info("预警已处理: alertId={}, handlerId={}", alertId, handlerId);

        return success;
    }

    @Override
    public List<InventoryAlert> getUnhandledAlerts() {
        return this.list(
            new LambdaQueryWrapper<InventoryAlert>()
                .eq(InventoryAlert::getIsHandled, InventoryAlert.NOT_HANDLED)
                .orderByDesc(InventoryAlert::getCreateTime)
        );
    }

    @Override
    public long countUnhandledAlerts() {
        return baseMapper.countUnhandledAlerts();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndSendAlerts() {
        log.info("开始执行库存预警检查任务...");
        
        List<InventoryAlert> unhandledAlerts = getUnhandledAlerts();
        
        if (CollectionUtils.isEmpty(unhandledAlerts)) {
            log.info("没有未处理的库存预警");
            return;
        }

        LocalDateTime cooldownThreshold = LocalDateTime.now().minus(ALERT_COOLDOWN_HOURS, ChronoUnit.HOURS);
        
        for (InventoryAlert alert : unhandledAlerts) {
            if (alert.getCreateTime() != null && alert.getCreateTime().isBefore(cooldownThreshold)) {
                log.info("重新发送预警通知: 物品={}", alert.getItemName());
                messageService.sendLowStockAlert(alert);
            }
        }

        log.info("库存预警检查任务完成，共处理 {} 条未处理预警", unhandledAlerts.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkItemAndGenerateAlert(InventoryItem item) {
        if (item == null || item.getStatus() == null || item.getStatus() != 1) {
            return;
        }

        createLowStockAlert(item);
        createOverStockAlert(item);
    }

    private boolean hasRecentUnhandledAlert(Long itemId, Integer alertType) {
        InventoryAlert latestAlert = baseMapper.selectLatestUnhandledAlert(itemId, alertType);
        
        if (latestAlert == null) {
            return false;
        }

        if (latestAlert.getCreateTime() == null) {
            return true;
        }

        LocalDateTime cooldownThreshold = LocalDateTime.now().minus(ALERT_COOLDOWN_HOURS, ChronoUnit.HOURS);
        
        return latestAlert.getCreateTime().isAfter(cooldownThreshold);
    }

    private InventoryAlert buildAlert(InventoryItem item, Integer alertType) {
        InventoryAlert alert = new InventoryAlert();
        alert.setItemId(item.getId());
        alert.setItemName(item.getItemName());
        alert.setItemCode(item.getItemCode());
        alert.setAlertType(alertType);
        alert.setCurrentQuantity(item.getCurrentQuantity());
        
        if (alertType == InventoryAlert.ALERT_TYPE_LOW_STOCK) {
            alert.setThresholdQuantity(item.getMinQuantity());
            alert.setAlertContent(String.format(
                "物品【%s】当前库存为 %d，低于最低库存阈值 %d，请及时补充！",
                item.getItemName(), item.getCurrentQuantity(), item.getMinQuantity()
            ));
        } else {
            alert.setThresholdQuantity(item.getMaxQuantity());
            alert.setAlertContent(String.format(
                "物品【%s】当前库存为 %d，超过最高库存阈值 %d，请注意库存积压！",
                item.getItemName(), item.getCurrentQuantity(), item.getMaxQuantity()
            ));
        }
        
        alert.setIsHandled(InventoryAlert.NOT_HANDLED);
        alert.setCreateTime(LocalDateTime.now());
        
        return alert;
    }
}
