package com.tobacco.cleaning.service.message.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import com.tobacco.cleaning.entity.system.SysRole;
import com.tobacco.cleaning.entity.system.SysUser;
import com.tobacco.cleaning.mapper.system.SysRoleMapper;
import com.tobacco.cleaning.mapper.system.SysUserMapper;
import com.tobacco.cleaning.service.message.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String INVENTORY_ALERT_CHANNEL = "inventory:alert";
    private static final String SYSTEM_NOTIFICATION_KEY = "system:notification:";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void sendInventoryAlert(InventoryAlert alert, List<Long> recipientUserIds) {
        if (alert == null) {
            return;
        }

        String title = buildAlertTitle(alert);
        String content = buildAlertContent(alert);

        log.info("【库存预警通知】标题: {}, 内容: {}", title, content);

        for (Long userId : recipientUserIds) {
            saveNotificationToRedis(userId, title, content, "inventory_alert");
        }

        publishToRedisChannel(title, content, alert);

        log.info("【库存预警通知】已发送给 {} 位用户", recipientUserIds.size());
    }

    @Override
    public void sendLowStockAlert(InventoryAlert alert) {
        List<Long> inventoryAdminIds = getInventoryAdminUserIds();
        
        if (inventoryAdminIds.isEmpty()) {
            log.warn("【库存预警通知】未找到库存管理员，预警消息无法发送");
            return;
        }

        sendInventoryAlert(alert, inventoryAdminIds);
    }

    @Override
    public void sendNotification(String title, String content, List<Long> userIds, String messageType) {
        log.info("【系统通知】标题: {}, 类型: {}, 接收用户数: {}", title, messageType, userIds.size());

        for (Long userId : userIds) {
            saveNotificationToRedis(userId, title, content, messageType);
        }
    }

    @Override
    public void sendToInventoryAdmins(String title, String content) {
        List<Long> inventoryAdminIds = getInventoryAdminUserIds();
        
        if (inventoryAdminIds.isEmpty()) {
            log.warn("【系统通知】未找到库存管理员");
            return;
        }

        sendNotification(title, content, inventoryAdminIds, "system");
    }

    private String buildAlertTitle(InventoryAlert alert) {
        if (alert.getAlertType() == InventoryAlert.ALERT_TYPE_LOW_STOCK) {
            return String.format("库存预警：%s 库存不足", alert.getItemName());
        } else if (alert.getAlertType() == InventoryAlert.ALERT_TYPE_OVER_STOCK) {
            return String.format("库存预警：%s 库存过剩", alert.getItemName());
        }
        return String.format("库存预警：%s", alert.getItemName());
    }

    private String buildAlertContent(InventoryAlert alert) {
        StringBuilder sb = new StringBuilder();
        sb.append("【库存预警通知】\n");
        sb.append("物品名称：").append(alert.getItemName()).append("\n");
        sb.append("物品编码：").append(alert.getItemCode()).append("\n");
        sb.append("当前库存：").append(alert.getCurrentQuantity()).append("\n");
        sb.append("预警阈值：").append(alert.getThresholdQuantity()).append("\n");
        
        if (alert.getAlertType() == InventoryAlert.ALERT_TYPE_LOW_STOCK) {
            sb.append("预警类型：库存不足\n");
            sb.append("请及时补充库存！");
        } else if (alert.getAlertType() == InventoryAlert.ALERT_TYPE_OVER_STOCK) {
            sb.append("预警类型：库存过剩\n");
            sb.append("请注意库存积压！");
        }
        
        sb.append("\n\n预警时间：").append(LocalDateTime.now().format(FORMATTER));
        
        return sb.toString();
    }

    private List<Long> getInventoryAdminUserIds() {
        List<Long> userIds = new ArrayList<>();

        List<SysRole> inventoryAdminRoles = roleMapper.selectList(
            new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, "INVENTORY_ADMIN")
                .eq(SysRole::getStatus, 1)
        );

        if (inventoryAdminRoles.isEmpty()) {
            List<SysRole> adminRoles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                    .in(SysRole::getRoleCode, "SUPER_ADMIN", "ADMIN")
                    .eq(SysRole::getStatus, 1)
            );
            
            for (SysRole role : adminRoles) {
                List<SysRole> userRoles = roleMapper.selectRolesByUserId(role.getId());
                List<SysUser> users = userMapper.selectList(
                    new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1)
                );
                for (SysUser user : users) {
                    if (!userIds.contains(user.getId())) {
                        userIds.add(user.getId());
                    }
                }
            }
        } else {
            for (SysRole role : inventoryAdminRoles) {
                List<SysUser> users = userMapper.selectList(
                    new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1)
                );
                for (SysUser user : users) {
                    List<SysRole> userRoles = roleMapper.selectRolesByUserId(user.getId());
                    for (SysRole userRole : userRoles) {
                        if (userRole.getId().equals(role.getId()) && !userIds.contains(user.getId())) {
                            userIds.add(user.getId());
                            break;
                        }
                    }
                }
            }
        }

        return userIds;
    }

    private void saveNotificationToRedis(Long userId, String title, String content, String messageType) {
        try {
            String key = SYSTEM_NOTIFICATION_KEY + userId;
            String notification = String.format(
                "{\"title\":\"%s\",\"content\":\"%s\",\"type\":\"%s\",\"time\":\"%s\",\"read\":false}",
                title.replace("\"", "\\\""),
                content.replace("\"", "\\\"").replace("\n", "\\n"),
                messageType,
                LocalDateTime.now().format(FORMATTER)
            );
            
            stringRedisTemplate.opsForList().leftPush(key, notification);
            stringRedisTemplate.opsForList().trim(key, 0, 99);

            log.debug("【消息通知】已保存通知到Redis, userId: {}, title: {}", userId, title);
        } catch (Exception e) {
            log.error("【消息通知】保存通知到Redis失败", e);
        }
    }

    private void publishToRedisChannel(String title, String content, InventoryAlert alert) {
        try {
            String message = String.format(
                "{\"title\":\"%s\",\"content\":\"%s\",\"itemId\":%d,\"itemName\":\"%s\",\"currentQuantity\":%d,\"thresholdQuantity\":%d,\"time\":\"%s\"}",
                title.replace("\"", "\\\""),
                content.replace("\"", "\\\"").replace("\n", "\\n"),
                alert.getItemId(),
                alert.getItemName().replace("\"", "\\\""),
                alert.getCurrentQuantity(),
                alert.getThresholdQuantity(),
                LocalDateTime.now().format(FORMATTER)
            );
            
            stringRedisTemplate.convertAndSend(INVENTORY_ALERT_CHANNEL, message);
            
            log.debug("【消息通知】已发布消息到Redis频道: {}", INVENTORY_ALERT_CHANNEL);
        } catch (Exception e) {
            log.error("【消息通知】发布消息到Redis频道失败", e);
        }
    }
}
