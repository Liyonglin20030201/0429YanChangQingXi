package com.tobacco.cleaning.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_item")
public class InventoryItem extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String itemName;
    private String itemCode;
    private Long categoryId;
    private Integer categoryType;
    private String specification;
    private String unit;
    private Integer currentQuantity;
    private Integer minQuantity;
    private Integer maxQuantity;
    private BigDecimal unitPrice;
    private String supplier;
    private String storageLocation;
    private Integer status;
    private String description;

    private transient String categoryName;
}
