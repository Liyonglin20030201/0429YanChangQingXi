package com.tobacco.cleaning.service.device;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.entity.device.DeviceType;

import java.util.List;

public interface DeviceTypeService extends IService<DeviceType> {
    
    List<DeviceType> listAll();
}
