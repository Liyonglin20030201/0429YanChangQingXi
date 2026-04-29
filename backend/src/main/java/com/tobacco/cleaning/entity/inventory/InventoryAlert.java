package com.tobacco.cleaning.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inventory_alert")
public class InventoryAlert implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long itemId;
    private String itemName;
    private String itemCode;
    private Integer alertType;
    private Integer currentQuantity;
    private Integer thresholdQuantity;
    private String alertContent;
    private Integer isHandled;
    private LocalDateTime handleTime;
    private Long handlerId;
    private String handleRemark;
    private LocalDateTime createTime;

    public static final int ALERT_TYPE_LOW_STOCK = 1;
    public static final int ALERT_TYPE_OVER_STOCK = 2;

    public static final int NOT_HANDLED = 0;
    public static final int HANDLED = 1;
}
