package com.tobacco.cleaning.service.device.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.device.DeviceInfo;
import com.tobacco.cleaning.entity.device.DeviceType;
import com.tobacco.cleaning.mapper.device.DeviceInfoMapper;
import com.tobacco.cleaning.mapper.device.DeviceTypeMapper;
import com.tobacco.cleaning.service.device.DeviceInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceInfoServiceImpl extends ServiceImpl<DeviceInfoMapper, DeviceInfo> implements DeviceInfoService {

    private final DeviceTypeMapper deviceTypeMapper;

    @Override
    public Page<DeviceInfo> pageQuery(PageQuery pageQuery, DeviceInfo query) {
        Page<DeviceInfo> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<DeviceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getDeviceName()), DeviceInfo::getDeviceName, query.getDeviceName())
               .like(StringUtils.hasText(query.getDeviceCode()), DeviceInfo::getDeviceCode, query.getDeviceCode())
               .eq(query.getDeviceTypeId() != null, DeviceInfo::getDeviceTypeId, query.getDeviceTypeId())
               .eq(query.getStatus() != null, DeviceInfo::getStatus, query.getStatus())
               .like(StringUtils.hasText(query.getWorkshop()), DeviceInfo::getWorkshop, query.getWorkshop())
               .orderByDesc(DeviceInfo::getCreateTime);

        Page<DeviceInfo> resultPage = this.page(page, wrapper);
        
        if (!resultPage.getRecords().isEmpty()) {
            List<Long> typeIds = resultPage.getRecords().stream()
                .map(DeviceInfo::getDeviceTypeId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
            
            if (!typeIds.isEmpty()) {
                List<DeviceType> types = deviceTypeMapper.selectBatchIds(typeIds);
                Map<Long, String> typeMap = types.stream()
                    .collect(Collectors.toMap(DeviceType::getId, DeviceType::getTypeName));
                
                resultPage.getRecords().forEach(device -> {
                    if (device.getDeviceTypeId() != null) {
                        device.setDeviceTypeName(typeMap.get(device.getDeviceTypeId()));
                    }
                });
            }
        }
        
        return resultPage;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        DeviceInfo device = new DeviceInfo();
        device.setId(id);
        device.setStatus(status);
        return this.updateById(device);
    }

    @Override
    public long countByStatus(Integer status) {
        return this.count(new LambdaQueryWrapper<DeviceInfo>().eq(DeviceInfo::getStatus, status));
    }
}
