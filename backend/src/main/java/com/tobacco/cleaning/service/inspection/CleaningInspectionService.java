package com.tobacco.cleaning.service.inspection;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;

import java.math.BigDecimal;

public interface CleaningInspectionService extends IService<CleaningInspection> {
    
    Page<CleaningInspection> pageQuery(PageQuery pageQuery, CleaningInspection query);
    
    BigDecimal calculatePassRate(Long deviceId, Integer days);
}
