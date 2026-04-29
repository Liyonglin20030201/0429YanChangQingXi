package com.tobacco.cleaning.mapper.inventory;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tobacco.cleaning.entity.inventory.InventoryAlert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface InventoryAlertMapper extends BaseMapper<InventoryAlert> {

    @Select("SELECT * FROM inventory_alert WHERE item_id = #{itemId} AND is_handled = 0 AND alert_type = #{alertType} ORDER BY create_time DESC LIMIT 1")
    InventoryAlert selectLatestUnhandledAlert(@Param("itemId") Long itemId, @Param("alertType") Integer alertType);

    @Select("SELECT * FROM inventory_alert WHERE item_id = #{itemId} AND is_handled = 0 AND create_time >= #{timeThreshold}")
    List<InventoryAlert> selectRecentUnhandledAlerts(@Param("itemId") Long itemId, @Param("timeThreshold") LocalDateTime timeThreshold);

    @Select("SELECT COUNT(*) FROM inventory_alert WHERE is_handled = 0")
    long countUnhandledAlerts();
}
