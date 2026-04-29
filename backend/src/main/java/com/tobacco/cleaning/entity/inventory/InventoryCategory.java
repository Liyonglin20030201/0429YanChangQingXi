package com.tobacco.cleaning.entity.inventory;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_category")
public class InventoryCategory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String categoryName;
    private String categoryCode;
    private Integer categoryType;
    private Long parentId;
    private String description;
}
