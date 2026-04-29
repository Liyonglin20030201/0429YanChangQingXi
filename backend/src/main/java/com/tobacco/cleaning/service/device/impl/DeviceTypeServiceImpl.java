package com.tobacco.cleaning.service.device.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.entity.device.DeviceType;
import com.tobacco.cleaning.mapper.device.DeviceTypeMapper;
import com.tobacco.cleaning.service.device.DeviceTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceTypeServiceImpl extends ServiceImpl<DeviceTypeMapper, DeviceType> implements DeviceTypeService {

    @Override
    public List<DeviceType> listAll() {
        return this.list(new LambdaQueryWrapper<DeviceType>()
            .orderByAsc(DeviceType::getCreateTime));
    }
}
