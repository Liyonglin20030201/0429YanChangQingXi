package com.tobacco.cleaning.service.inspection.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tobacco.cleaning.common.PageQuery;
import com.tobacco.cleaning.dto.PassRateQueryDTO;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.mapper.inspection.CleaningInspectionMapper;
import com.tobacco.cleaning.service.inspection.CleaningInspectionService;
import com.tobacco.cleaning.vo.PassRateDimensionVO;
import com.tobacco.cleaning.vo.PassRateStatisticsVO;
import com.tobacco.cleaning.vo.PassRateTrendVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleaningInspectionServiceImpl extends ServiceImpl<CleaningInspectionMapper, CleaningInspection> 
        implements CleaningInspectionService {

    @Override
    public Page<CleaningInspection> pageQuery(PageQuery pageQuery, CleaningInspection query) {
        Page<CleaningInspection> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        
        LambdaQueryWrapper<CleaningInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getDeviceId() != null, CleaningInspection::getDeviceId, query.getDeviceId())
               .eq(query.getOverallResult() != null, CleaningInspection::getOverallResult, query.getOverallResult())
               .orderByDesc(CleaningInspection::getInspectionTime);

        return this.page(page, wrapper);
    }

    @Override
    public BigDecimal calculatePassRate(Long deviceId, Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        LambdaQueryWrapper<CleaningInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CleaningInspection::getDeviceId, deviceId)
               .ge(CleaningInspection::getInspectionTime, startDate.atStartOfDay())
               .le(CleaningInspection::getInspectionTime, endDate.plusDays(1).atStartOfDay());

        List<CleaningInspection> inspections = this.list(wrapper);
        
        if (inspections.isEmpty()) {
            return BigDecimal.ZERO;
        }

        long passCount = inspections.stream()
                .filter(i -> i.getOverallResult() != null && i.getOverallResult() == 1)
                .count();

        return BigDecimal.valueOf(passCount * 100.0 / inspections.size())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public PassRateTrendVO getTrendAnalysis(PassRateQueryDTO queryDTO) {
        LocalDate endDate = queryDTO.getEndDate() != null ? queryDTO.getEndDate() : LocalDate.now();
        LocalDate startDate = queryDTO.getStartDate();
        
        if (startDate == null) {
            Integer days = queryDTO.getDays() != null ? queryDTO.getDays() : 30;
            startDate = endDate.minusDays(days);
        }

        String periodType = "day";
        long dateDiff = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        if (dateDiff > 90) {
            periodType = "month";
        } else if (dateDiff > 30) {
            periodType = "week";
        }

        List<PassRateStatisticsVO> trendData = baseMapper.statisticsByTimePeriod(
                startDate, endDate, periodType, queryDTO.getDeviceTypeId(), queryDTO.getWorkshop());

        Map<String, Object> overallStats = baseMapper.calculateOverallStatistics(
                startDate, endDate, queryDTO.getDeviceTypeId(), queryDTO.getWorkshop());

        List<String> categories = trendData.stream()
                .map(PassRateStatisticsVO::getGroupName)
                .collect(Collectors.toList());

        List<BigDecimal> passRates = trendData.stream()
                .map(PassRateStatisticsVO::getPassRate)
                .collect(Collectors.toList());

        List<PassRateTrendVO.SeriesData> series = new ArrayList<>();
        series.add(PassRateTrendVO.SeriesData.builder()
                .name("合格率")
                .data(passRates)
                .type("line")
                .color("#409EFF")
                .build());

        PassRateTrendVO.SummaryData summary = buildSummaryData(overallStats);

        return PassRateTrendVO.builder()
                .categories(categories)
                .series(series)
                .summary(summary)
                .build();
    }

    @Override
    public PassRateDimensionVO getDimensionAnalysis(String dimensionType, PassRateQueryDTO queryDTO) {
        LocalDate endDate = queryDTO.getEndDate() != null ? queryDTO.getEndDate() : LocalDate.now();
        LocalDate startDate = queryDTO.getStartDate();
        
        if (startDate == null) {
            Integer days = queryDTO.getDays() != null ? queryDTO.getDays() : 30;
            startDate = endDate.minusDays(days);
        }

        List<PassRateStatisticsVO> statistics;
        
        switch (dimensionType.toLowerCase()) {
            case "workshop":
                statistics = baseMapper.statisticsByWorkshop(startDate, endDate, queryDTO.getWorkshop());
                break;
            case "devicetype":
            case "device_type":
                statistics = baseMapper.statisticsByDeviceType(startDate, endDate, queryDTO.getDeviceTypeId());
                break;
            default:
                statistics = new ArrayList<>();
        }

        List<PassRateDimensionVO.DimensionItem> items = statistics.stream()
                .map(this::convertToDimensionItem)
                .sorted(Comparator.comparing(PassRateDimensionVO.DimensionItem::getPassRate).reversed())
                .collect(Collectors.toList());

        List<String> labels = items.stream()
                .map(PassRateDimensionVO.DimensionItem::getDimensionName)
                .collect(Collectors.toList());

        List<BigDecimal> passRates = items.stream()
                .map(PassRateDimensionVO.DimensionItem::getPassRate)
                .collect(Collectors.toList());

        List<Long> totalCounts = items.stream()
                .map(PassRateDimensionVO.DimensionItem::getTotalCount)
                .collect(Collectors.toList());

        PassRateDimensionVO.ChartData chartData = PassRateDimensionVO.ChartData.builder()
                .labels(labels)
                .passRates(passRates)
                .totalCounts(totalCounts)
                .build();

        return PassRateDimensionVO.builder()
                .items(items)
                .chartData(chartData)
                .build();
    }

    private PassRateDimensionVO.DimensionItem convertToDimensionItem(PassRateStatisticsVO vo) {
        return PassRateDimensionVO.DimensionItem.builder()
                .dimensionKey(vo.getGroupKey())
                .dimensionName(vo.getGroupName() != null ? vo.getGroupName() : vo.getGroupKey())
                .passRate(vo.getPassRate() != null ? vo.getPassRate() : BigDecimal.ZERO)
                .totalCount(vo.getTotalCount() != null ? vo.getTotalCount() : 0L)
                .passCount(vo.getPassCount() != null ? vo.getPassCount() : 0L)
                .failCount(vo.getFailCount() != null ? vo.getFailCount() : 0L)
                .build();
    }

    private PassRateTrendVO.SummaryData buildSummaryData(Map<String, Object> stats) {
        if (stats == null || stats.isEmpty()) {
            return PassRateTrendVO.SummaryData.builder()
                    .overallPassRate(BigDecimal.ZERO)
                    .totalInspections(0L)
                    .passCount(0L)
                    .failCount(0L)
                    .maxPassRate(BigDecimal.ZERO)
                    .minPassRate(BigDecimal.ZERO)
                    .avgPassRate(BigDecimal.ZERO)
                    .build();
        }

        return PassRateTrendVO.SummaryData.builder()
                .overallPassRate(getBigDecimalFromMap(stats, "overall_pass_rate"))
                .totalInspections(getLongFromMap(stats, "total_count"))
                .passCount(getLongFromMap(stats, "pass_count"))
                .failCount(getLongFromMap(stats, "fail_count"))
                .maxPassRate(getBigDecimalFromMap(stats, "max_pass_rate"))
                .minPassRate(getBigDecimalFromMap(stats, "min_pass_rate"))
                .avgPassRate(getBigDecimalFromMap(stats, "avg_pass_rate"))
                .build();
    }

    private BigDecimal getBigDecimalFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        return new BigDecimal(value.toString());
    }

    private Long getLongFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return 0L;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }
}
