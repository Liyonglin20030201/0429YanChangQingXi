package com.tobacco.cleaning.service.inspection;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.dto.PassRateQueryDTO;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.vo.PassRateDimensionVO;
import com.tobacco.cleaning.vo.PassRateTrendVO;

import java.math.BigDecimal;

public interface CleaningInspectionService extends IService<CleaningInspection> {
    
    Page<CleaningInspection> pageQuery(PageQuery pageQuery, CleaningInspection query);
    
    BigDecimal calculatePassRate(Long deviceId, Integer days);
    
    PassRateTrendVO getTrendAnalysis(PassRateQueryDTO queryDTO);
    
    PassRateDimensionVO getDimensionAnalysis(String dimensionType, PassRateQueryDTO queryDTO);
}
