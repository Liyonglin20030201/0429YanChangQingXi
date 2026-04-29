package com.tobacco.cleaning.service.inventory.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import com.tobacco.cleaning.entity.inventory.InventoryCategory;
import com.tobacco.cleaning.entity.inventory.InventoryItem;
import com.tobacco.cleaning.entity.inventory.InventoryTransaction;
import com.tobacco.cleaning.mapper.inventory.InventoryCategoryMapper;
import com.tobacco.cleaning.mapper.inventory.InventoryItemMapper;
import com.tobacco.cleaning.mapper.inventory.InventoryTransactionMapper;
import com.tobacco.cleaning.service.inventory.InventoryAlertService;
import com.tobacco.cleaning.service.inventory.InventoryItemService;
import com.tobacco.cleaning.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryItemServiceImpl extends ServiceImpl<InventoryItemMapper, InventoryItem> 
        implements InventoryItemService {

    private final InventoryCategoryMapper categoryMapper;
    private final InventoryTransactionMapper transactionMapper;
    private final InventoryAlertService inventoryAlertService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public Page<InventoryItem> pageQuery(PageQuery pageQuery, InventoryItem query) {
        Page<InventoryItem> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<InventoryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getItemName()), InventoryItem::getItemName, query.getItemName())
               .like(StringUtils.hasText(query.getItemCode()), InventoryItem::getItemCode, query.getItemCode())
               .eq(query.getCategoryId() != null, InventoryItem::getCategoryId, query.getCategoryId())
               .eq(query.getCategoryType() != null, InventoryItem::getCategoryType, query.getCategoryType())
               .eq(query.getStatus() != null, InventoryItem::getStatus, query.getStatus())
               .orderByDesc(InventoryItem::getCreateTime);

        Page<InventoryItem> resultPage = this.page(page, wrapper);
        
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> categoryIds = resultPage.getRecords().stream()
                .map(InventoryItem::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
            
            if (!categoryIds.isEmpty()) {
                List<InventoryCategory> categories = categoryMapper.selectBatchIds(categoryIds);
                Map<Long, String> categoryMap = categories.stream()
                    .collect(Collectors.toMap(InventoryCategory::getId, InventoryCategory::getCategoryName));
                
                resultPage.getRecords().forEach(item -> {
                    if (item.getCategoryId() != null) {
                        item.setCategoryName(categoryMap.get(item.getCategoryId()));
                    }
                });
            }
        }
        
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean stockIn(Long itemId, Integer quantity, String remark) {
        if (itemId == null || quantity == null || quantity <= 0) {
            log.warn("入库参数无效: itemId={}, quantity={}", itemId, quantity);
            return false;
        }

        InventoryItem item = this.getById(itemId);
        if (item == null) {
            log.warn("物品不存在: itemId={}", itemId);
            return false;
        }

        int newQuantity = (item.getCurrentQuantity() != null ? item.getCurrentQuantity() : 0) + quantity;
        item.setCurrentQuantity(newQuantity);
        
        boolean success = this.updateById(item);
        if (!success) {
            log.error("更新库存失败: itemId={}", itemId);
            return false;
        }

        createTransaction(item, quantity, 1, remark, null);
        log.info("入库成功: itemId={}, itemName={}, quantity={}", itemId, item.getItemName(), quantity);

        inventoryAlertService.checkItemAndGenerateAlert(item);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean stockOut(Long itemId, Integer quantity, String remark, Long relatedTaskId) {
        if (itemId == null || quantity == null || quantity <= 0) {
            log.warn("出库参数无效: itemId={}, quantity={}", itemId, quantity);
            return false;
        }

        InventoryItem item = this.getById(itemId);
        if (item == null) {
            log.warn("物品不存在: itemId={}", itemId);
            return false;
        }

        int currentQuantity = item.getCurrentQuantity() != null ? item.getCurrentQuantity() : 0;
        if (currentQuantity < quantity) {
            log.warn("库存不足: itemId={}, current={}, required={}", itemId, currentQuantity, quantity);
            return false;
        }

        int newQuantity = currentQuantity - quantity;
        item.setCurrentQuantity(newQuantity);
        
        boolean success = this.updateById(item);
        if (!success) {
            log.error("更新库存失败: itemId={}", itemId);
            return false;
        }

        createTransaction(item, -quantity, 2, remark, relatedTaskId);
        log.info("出库成功: itemId={}, itemName={}, quantity={}", itemId, item.getItemName(), quantity);

        inventoryAlertService.checkItemAndGenerateAlert(item);

        return true;
    }

    @Override
    public List<InventoryItem> getLowStockItems() {
        LambdaQueryWrapper<InventoryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(InventoryItem::getCurrentQuantity)
               .isNotNull(InventoryItem::getMinQuantity)
               .apply("current_quantity <= min_quantity")
               .eq(InventoryItem::getStatus, 1)
               .orderByAsc(InventoryItem::getCurrentQuantity);

        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkLowStockAndGenerateAlert() {
        log.info("开始检查低库存并生成预警...");

        List<InventoryItem> lowStockItems = getLowStockItems();
        
        if (lowStockItems.isEmpty()) {
            log.info("没有低库存物品");
            return;
        }

        log.info("发现 {} 个低库存物品，开始生成预警...", lowStockItems.size());

        for (InventoryItem item : lowStockItems) {
            inventoryAlertService.checkItemAndGenerateAlert(item);
        }

        log.info("低库存预警检查完成");
    }

    private void createTransaction(InventoryItem item, Integer quantity, Integer transactionType, 
                                    String remark, Long relatedTaskId) {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setTransactionNo(generateTransactionNo(transactionType));
        transaction.setItemId(item.getId());
        transaction.setItemName(item.getItemName());
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);
        
        int currentQuantity = item.getCurrentQuantity() != null ? item.getCurrentQuantity() : 0;
        transaction.setBalanceQuantity(currentQuantity);
        transaction.setUnitPrice(item.getUnitPrice());
        
        if (item.getUnitPrice() != null && quantity != null) {
            transaction.setTotalAmount(item.getUnitPrice().multiply(BigDecimal.valueOf(Math.abs(quantity))));
        }
        
        transaction.setRelatedTaskId(relatedTaskId);
        transaction.setRemark(remark);
        transaction.setTransactionTime(LocalDateTime.now());
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId != null) {
            transaction.setOperatorId(currentUserId);
            transaction.setOperatorName(SecurityUtils.getCurrentUsername());
        }

        transactionMapper.insert(transaction);
        log.debug("已创建库存交易记录: transactionNo={}, itemName={}, quantity={}", 
                transaction.getTransactionNo(), item.getItemName(), quantity);
    }

    private String generateTransactionNo(Integer transactionType) {
        String prefix;
        switch (transactionType) {
            case 1:
                prefix = "IN";
                break;
            case 2:
                prefix = "OUT";
                break;
            case 3:
                prefix = "ADJ";
                break;
            default:
                prefix = "TRX";
        }
        return prefix + LocalDateTime.now().format(FORMATTER) + 
               String.format("%04d", (int) (Math.random() * 10000));
    }
}
