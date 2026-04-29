package com.tobacco.cleaning.service.message;

import com.tobacco.cleaning.entity.inventory.InventoryAlert;

import java.util.List;

public interface MessageService {

    void sendInventoryAlert(InventoryAlert alert, List<Long> recipientUserIds);

    void sendLowStockAlert(InventoryAlert alert);

    void sendNotification(String title, String content, List<Long> userIds, String messageType);

    void sendToInventoryAdmins(String title, String content);
}
