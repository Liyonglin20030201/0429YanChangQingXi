package com.tobacco.cleaning.mapper.inventory;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tobacco.cleaning.entity.inventory.InventoryTransaction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryTransactionMapper extends BaseMapper<InventoryTransaction> {
}
