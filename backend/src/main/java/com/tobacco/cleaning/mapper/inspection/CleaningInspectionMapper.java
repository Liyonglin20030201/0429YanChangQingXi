package com.tobacco.cleaning.mapper.inspection;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.vo.PassRateStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface CleaningInspectionMapper extends BaseMapper<CleaningInspection> {

    List<PassRateStatisticsVO> statisticsByWorkshop(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("workshop") String workshop);

    List<PassRateStatisticsVO> statisticsByDeviceType(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("deviceTypeId") Long deviceTypeId);

    List<PassRateStatisticsVO> statisticsByTimePeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("periodType") String periodType,
            @Param("deviceTypeId") Long deviceTypeId,
            @Param("workshop") String workshop);

    Map<String, Object> calculateOverallStatistics(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("deviceTypeId") Long deviceTypeId,
            @Param("workshop") String workshop);
}
