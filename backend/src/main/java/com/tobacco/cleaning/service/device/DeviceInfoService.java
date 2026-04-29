package com.tobacco.cleaning.service.device;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.device.DeviceInfo;

public interface DeviceInfoService extends IService<DeviceInfo> {
    
    Page<DeviceInfo> pageQuery(PageQuery pageQuery, DeviceInfo query);
    
    boolean updateStatus(Long id, Integer status);
    
    long countByStatus(Integer status);
}
