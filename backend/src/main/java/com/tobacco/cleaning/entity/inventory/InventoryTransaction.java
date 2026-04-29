package com.tobacco.cleaning.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("inventory_transaction")
public class InventoryTransaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String transactionNo;
    private Long itemId;
    private String itemName;
    private Integer transactionType;
    private Integer quantity;
    private Integer balanceQuantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Long relatedTaskId;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime transactionTime;
    private LocalDateTime createTime;

    public static final int TRANSACTION_TYPE_IN = 1;
    public static final int TRANSACTION_TYPE_OUT = 2;
    public static final int TRANSACTION_TYPE_ADJUST = 3;
}
