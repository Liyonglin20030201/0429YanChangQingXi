package com.tobacco.cleaning.service.statistics.impl;

import com.tobacco.cleaning.dto.AgentStatisticsQueryDTO;
import com.tobacco.cleaning.entity.device.DeviceInfo;
import com.tobacco.cleaning.entity.task.CleaningTask;
import com.tobacco.cleaning.entity.task.CleaningTaskRecord;
import com.tobacco.cleaning.mapper.device.DeviceInfoMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskRecordMapper;
import com.tobacco.cleaning.service.statistics.AgentUsageStatisticsService;
import com.tobacco.cleaning.vo.AgentStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentUsageStatisticsServiceImpl implements AgentUsageStatisticsService {

    private final CleaningTaskMapper taskMapper;
    private final CleaningTaskRecordMapper taskRecordMapper;
    private final DeviceInfoMapper deviceInfoMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter WEEK_FORMATTER = DateTimeFormatter.ofPattern("yyyy年第W周");

    private static final String[] CHART_COLORS = {
        "#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399",
        "#00BFFF", "#32CD32", "#FFA500", "#FF4500", "#9370DB"
    };

    @Override
    public AgentStatisticsVO getStatistics(AgentStatisticsQueryDTO query) {
        if (query.getStartTime() == null || query.getEndTime() == null) {
            query = adjustTimeRange(query);
        }

        AgentStatisticsVO.TrendChartData trendChart = buildTrendChart(query);
        AgentStatisticsVO.BarChartData costChart = buildCostChart(query);
        List<AgentStatisticsVO.DimensionStat> dimensionStats = buildDimensionStats(query);
        AgentStatisticsVO.SummaryData summary = buildSummary(query);

        return AgentStatisticsVO.builder()
            .trendChart(trendChart)
            .costChart(costChart)
            .dimensionStats(dimensionStats)
            .summary(summary)
            .build();
    }

    @Override
    public AgentStatisticsVO getTrendChart(AgentStatisticsQueryDTO query) {
        if (query.getStartTime() == null || query.getEndTime() == null) {
            query = adjustTimeRange(query);
        }
        
        AgentStatisticsVO.TrendChartData trendChart = buildTrendChart(query);
        
        return AgentStatisticsVO.builder()
            .trendChart(trendChart)
            .build();
    }

    @Override
    public AgentStatisticsVO getCostChart(AgentStatisticsQueryDTO query) {
        if (query.getStartTime() == null || query.getEndTime() == null) {
            query = adjustTimeRange(query);
        }
        
        AgentStatisticsVO.BarChartData costChart = buildCostChart(query);
        
        return AgentStatisticsVO.builder()
            .costChart(costChart)
            .build();
    }

    private AgentStatisticsQueryDTO adjustTimeRange(AgentStatisticsQueryDTO query) {
        if (query == null) {
            query = new AgentStatisticsQueryDTO();
        }
        if (query.getPeriodType() == null) {
            query.setPeriodType("day");
        }
        
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime;
        
        switch (query.getPeriodType()) {
            case "week":
                startTime = endTime.minus(4, ChronoUnit.WEEKS);
                break;
            case "month":
                startTime = endTime.minus(3, ChronoUnit.MONTHS);
                break;
            case "day":
            default:
                startTime = endTime.minus(7, ChronoUnit.DAYS);
        }
        
        query.setStartTime(startTime);
        query.setEndTime(endTime);
        
        return query;
    }

    private List<CleaningTaskRecord> getRelevantRecords(AgentStatisticsQueryDTO query) {
        List<CleaningTask> tasks = taskMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CleaningTask>()
                .ge(query.getStartTime() != null, CleaningTask::getActualStartTime, query.getStartTime())
                .le(query.getEndTime() != null, CleaningTask::getActualEndTime, query.getEndTime())
                .eq(query.getDeviceId() != null, CleaningTask::getDeviceId, query.getDeviceId())
                .orderByAsc(CleaningTask::getActualStartTime)
        );

        if (CollectionUtils.isEmpty(tasks)) {
            return new ArrayList<>();
        }

        List<Long> taskIds = tasks.stream()
            .map(CleaningTask::getId)
            .collect(Collectors.toList());

        List<CleaningTaskRecord> records = taskRecordMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CleaningTaskRecord>()
                .in(CleaningTaskRecord::getTaskId, taskIds)
        );

        return records;
    }

    private BigDecimal getAgentQuantity(CleaningTaskRecord record) {
        if (record.getCleaningAgentQuantity() != null) {
            return record.getCleaningAgentQuantity();
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal getAgentCost(CleaningTaskRecord record) {
        if (record.getCleaningAgentCost() != null) {
            return record.getCleaningAgentCost();
        }
        if (record.getCleaningAgentQuantity() != null) {
            BigDecimal defaultUnitPrice = new BigDecimal("100.0");
            return record.getCleaningAgentQuantity().multiply(defaultUnitPrice);
        }
        return BigDecimal.ZERO;
    }

    private String getAgentUnit(CleaningTaskRecord record) {
        if (record.getCleaningAgentUnit() != null && !record.getCleaningAgentUnit().isEmpty()) {
            return record.getCleaningAgentUnit();
        }
        return "L";
    }

    private AgentStatisticsVO.TrendChartData buildTrendChart(AgentStatisticsQueryDTO query) {
        List<String> categories = generateCategories(query);
        
        Map<String, Map<String, Object>> periodData = new LinkedHashMap<>();
        for (String category : categories) {
            periodData.put(category, new HashMap<>());
            periodData.get(category).put("quantity", BigDecimal.ZERO);
            periodData.get(category).put("cost", BigDecimal.ZERO);
        }

        List<CleaningTaskRecord> records = getRelevantRecords(query);
        
        for (CleaningTaskRecord record : records) {
            if (record.getCleaningAgentUsed() == null || record.getCreateTime() == null) {
                continue;
            }
            
            BigDecimal usedQty = getAgentQuantity(record);
            if (usedQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            
            String periodKey = getPeriodKey(record.getCreateTime(), query.getPeriodType());
            Map<String, Object> data = periodData.get(periodKey);
            
            if (data != null) {
                BigDecimal currentQty = (BigDecimal) data.get("quantity");
                BigDecimal currentCost = (BigDecimal) data.get("cost");
                
                BigDecimal usedCost = getAgentCost(record);
                
                data.put("quantity", currentQty.add(usedQty));
                data.put("cost", currentCost.add(usedCost));
            }
        }

        List<Object> quantityData = new ArrayList<>();
        List<Object> costData = new ArrayList<>();
        
        for (String category : categories) {
            Map<String, Object> data = periodData.get(category);
            quantityData.add(data.get("quantity"));
            costData.add(data.get("cost"));
        }

        List<AgentStatisticsVO.Series> series = new ArrayList<>();
        
        series.add(AgentStatisticsVO.Series.builder()
            .name("消耗量")
            .type("line")
            .data(quantityData)
            .smooth(true)
            .showSymbol(true)
            .lineStyle(AgentStatisticsVO.LineStyle.builder().width(2).build())
            .build());
        
        series.add(AgentStatisticsVO.Series.builder()
            .name("成本")
            .type("line")
            .data(costData)
            .smooth(true)
            .showSymbol(true)
            .lineStyle(AgentStatisticsVO.LineStyle.builder().width(2).build())
            .build());

        Map<String, Object> tooltip = new HashMap<>();
        tooltip.put("trigger", "axis");
        tooltip.put("axisPointer", Map.of("type", "cross"));

        Map<String, Object> legend = new HashMap<>();
        legend.put("data", Arrays.asList("消耗量", "成本"));
        legend.put("top", "0");

        Map<String, Object> grid = new HashMap<>();
        grid.put("left", "3%");
        grid.put("right", "4%");
        grid.put("bottom", "3%");
        grid.put("containLabel", true);

        return AgentStatisticsVO.TrendChartData.builder()
            .categories(categories)
            .series(series)
            .tooltip(tooltip)
            .legend(legend)
            .grid(grid)
            .build();
    }

    private AgentStatisticsVO.BarChartData buildCostChart(AgentStatisticsQueryDTO query) {
        String dimension = query.getDimension() != null ? query.getDimension() : "workshop";
        
        Map<String, Map<String, Object>> statMap = new LinkedHashMap<>();
        
        List<DeviceInfo> devices = deviceInfoMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DeviceInfo>()
                .orderByAsc(DeviceInfo::getId)
        );

        Map<Long, DeviceInfo> deviceMap = devices.stream()
            .collect(Collectors.toMap(DeviceInfo::getId, d -> d));

        List<CleaningTaskRecord> records = getRelevantRecords(query);
        
        for (CleaningTaskRecord record : records) {
            if (record.getCleaningAgentUsed() == null) {
                continue;
            }

            BigDecimal usedQty = getAgentQuantity(record);
            if (usedQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            CleaningTask task = taskMapper.selectById(record.getTaskId());
            if (task == null || task.getDeviceId() == null) {
                continue;
            }

            DeviceInfo device = deviceMap.get(task.getDeviceId());
            if (device == null) {
                continue;
            }

            String key;
            String keyName;
            
            switch (dimension) {
                case "deviceType":
                    key = device.getDeviceType() != null ? device.getDeviceType().toString() : "unknown";
                    keyName = device.getDeviceTypeText() != null ? device.getDeviceTypeText() : "未知类型";
                    break;
                case "workshop":
                default:
                    key = device.getWorkshopCode() != null ? device.getWorkshopCode() : "unknown";
                    keyName = device.getWorkshop() != null ? device.getWorkshop() : "未知车间";
            }

            statMap.computeIfAbsent(key, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("name", keyName);
                m.put("quantity", BigDecimal.ZERO);
                m.put("cost", BigDecimal.ZERO);
                return m;
            });

            Map<String, Object> data = statMap.get(key);
            BigDecimal currentQty = (BigDecimal) data.get("quantity");
            BigDecimal currentCost = (BigDecimal) data.get("cost");
            
            BigDecimal usedCost = getAgentCost(record);
            
            data.put("quantity", currentQty.add(usedQty));
            data.put("cost", currentCost.add(usedCost));
        }

        List<String> categories = new ArrayList<>();
        List<Object> quantityData = new ArrayList<>();
        List<Object> costData = new ArrayList<>();
        
        int colorIndex = 0;
        for (Map.Entry<String, Map<String, Object>> entry : statMap.entrySet()) {
            categories.add((String) entry.getValue().get("name"));
            quantityData.add(entry.getValue().get("quantity"));
            costData.add(entry.getValue().get("cost"));
            colorIndex++;
        }

        List<AgentStatisticsVO.Series> series = new ArrayList<>();
        
        series.add(AgentStatisticsVO.Series.builder()
            .name("消耗量")
            .type("bar")
            .data(quantityData)
            .barWidth("40%")
            .itemStyle(AgentStatisticsVO.ItemStyle.builder()
                .color(CHART_COLORS[0])
                .borderRadius("4,4,0,0")
                .build())
            .build());
        
        series.add(AgentStatisticsVO.Series.builder()
            .name("成本(元)")
            .type("bar")
            .data(costData)
            .barWidth("40%")
            .itemStyle(AgentStatisticsVO.ItemStyle.builder()
                .color(CHART_COLORS[1])
                .borderRadius("4,4,0,0")
                .build())
            .build());

        Map<String, Object> tooltip = new HashMap<>();
        tooltip.put("trigger", "axis");
        tooltip.put("axisPointer", Map.of("type", "shadow"));

        Map<String, Object> legend = new HashMap<>();
        legend.put("data", Arrays.asList("消耗量", "成本(元)"));
        legend.put("top", "0");

        return AgentStatisticsVO.BarChartData.builder()
            .categories(categories)
            .series(series)
            .tooltip(tooltip)
            .legend(legend)
            .build();
    }

    private List<AgentStatisticsVO.DimensionStat> buildDimensionStats(AgentStatisticsQueryDTO query) {
        List<AgentStatisticsVO.DimensionStat> stats = new ArrayList<>();
        
        stats.add(buildDimensionStat(query, "workshop", "按车间统计"));
        stats.add(buildDimensionStat(query, "deviceType", "按设备类型统计"));
        
        return stats;
    }

    private AgentStatisticsVO.DimensionStat buildDimensionStat(AgentStatisticsQueryDTO query, 
                                                                 String dimension, String dimensionName) {
        Map<String, Map<String, Object>> statMap = new LinkedHashMap<>();
        
        List<DeviceInfo> devices = deviceInfoMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DeviceInfo>()
        );

        Map<Long, DeviceInfo> deviceMap = devices.stream()
            .collect(Collectors.toMap(DeviceInfo::getId, d -> d));

        List<CleaningTaskRecord> records = getRelevantRecords(query);
        
        for (CleaningTaskRecord record : records) {
            if (record.getCleaningAgentUsed() == null) {
                continue;
            }

            BigDecimal usedQty = getAgentQuantity(record);
            if (usedQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            CleaningTask task = taskMapper.selectById(record.getTaskId());
            if (task == null || task.getDeviceId() == null) {
                continue;
            }

            DeviceInfo device = deviceMap.get(task.getDeviceId());
            if (device == null) {
                continue;
            }

            String key;
            String keyName;
            
            switch (dimension) {
                case "deviceType":
                    key = device.getDeviceType() != null ? device.getDeviceType().toString() : "unknown";
                    keyName = device.getDeviceTypeText() != null ? device.getDeviceTypeText() : "未知类型";
                    break;
                case "workshop":
                default:
                    key = device.getWorkshopCode() != null ? device.getWorkshopCode() : "unknown";
                    keyName = device.getWorkshop() != null ? device.getWorkshop() : "未知车间";
            }

            statMap.computeIfAbsent(key, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("name", keyName);
                m.put("totalQuantity", BigDecimal.ZERO);
                m.put("totalCost", BigDecimal.ZERO);
                m.put("agentDetails", new HashMap<String, AgentStatisticsVO.AgentDetail>());
                return m;
            });

            Map<String, Object> data = statMap.get(key);
            BigDecimal currentQty = (BigDecimal) data.get("totalQuantity");
            BigDecimal currentCost = (BigDecimal) data.get("totalCost");
            
            BigDecimal usedCost = getAgentCost(record);
            String unit = getAgentUnit(record);
            
            data.put("totalQuantity", currentQty.add(usedQty));
            data.put("totalCost", currentCost.add(usedCost));

            Map<String, AgentStatisticsVO.AgentDetail> agentDetails = 
                (Map<String, AgentStatisticsVO.AgentDetail>) data.get("agentDetails");
            
            String agentName = record.getCleaningAgentUsed().split(",")[0].trim();
            
            BigDecimal finalUsedQty = usedQty;
            BigDecimal finalUsedCost = usedCost;
            agentDetails.computeIfAbsent(agentName, an -> 
                AgentStatisticsVO.AgentDetail.builder()
                    .agentName(an)
                    .unit(unit)
                    .quantity(BigDecimal.ZERO)
                    .unitPrice(finalUsedQty.compareTo(BigDecimal.ZERO) > 0 
                        ? finalUsedCost.divide(finalUsedQty, 2, RoundingMode.HALF_UP) 
                        : BigDecimal.ZERO)
                    .cost(BigDecimal.ZERO)
                    .build()
            );

            AgentStatisticsVO.AgentDetail detail = agentDetails.get(agentName);
            detail.setQuantity(detail.getQuantity().add(usedQty));
            detail.setCost(detail.getCost().add(usedCost));
        }

        BigDecimal totalQty = statMap.values().stream()
            .map(m -> (BigDecimal) m.get("totalQuantity"))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCost = statMap.values().stream()
            .map(m -> (BigDecimal) m.get("totalCost"))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<AgentStatisticsVO.AgentDetail> allDetails = new ArrayList<>();
        statMap.values().forEach(m -> {
            Map<String, AgentStatisticsVO.AgentDetail> agentMap = 
                (Map<String, AgentStatisticsVO.AgentDetail>) m.get("agentDetails");
            allDetails.addAll(agentMap.values());
        });

        return AgentStatisticsVO.DimensionStat.builder()
            .dimension(dimension)
            .dimensionName(dimensionName)
            .totalQuantity(totalQty)
            .totalCost(totalCost)
            .unit("L")
            .agentDetails(allDetails)
            .build();
    }

    private AgentStatisticsVO.SummaryData buildSummary(AgentStatisticsQueryDTO query) {
        List<CleaningTaskRecord> records = getRelevantRecords(query);
        
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        
        for (CleaningTaskRecord record : records) {
            if (record.getCleaningAgentUsed() != null) {
                BigDecimal usedQty = getAgentQuantity(record);
                if (usedQty.compareTo(BigDecimal.ZERO) > 0) {
                    totalQty = totalQty.add(usedQty);
                    totalCost = totalCost.add(getAgentCost(record));
                }
            }
        }

        return AgentStatisticsVO.SummaryData.builder()
            .totalQuantity(totalQty)
            .totalCost(totalCost)
            .recordCount(records.size())
            .unit("L")
            .periodType(query.getPeriodType() != null ? query.getPeriodType() : "day")
            .startDate(query.getStartTime() != null ? query.getStartTime().format(DATE_FORMATTER) : null)
            .endDate(query.getEndTime() != null ? query.getEndTime().format(DATE_FORMATTER) : null)
            .build();
    }

    private List<String> generateCategories(AgentStatisticsQueryDTO query) {
        List<String> categories = new ArrayList<>();
        
        LocalDateTime start = query.getStartTime();
        LocalDateTime end = query.getEndTime();
        
        if (start == null || end == null) {
            return categories;
        }

        String periodType = query.getPeriodType() != null ? query.getPeriodType() : "day";

        switch (periodType) {
            case "month":
                LocalDate startMonth = start.toLocalDate().withDayOfMonth(1);
                LocalDate endMonth = end.toLocalDate().withDayOfMonth(1);
                
                while (!startMonth.isAfter(endMonth)) {
                    categories.add(startMonth.format(MONTH_FORMATTER));
                    startMonth = startMonth.plus(1, ChronoUnit.MONTHS);
                }
                break;

            case "week":
                LocalDate startWeek = start.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate endWeek = end.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                
                while (!startWeek.isAfter(endWeek)) {
                    categories.add(startWeek.format(DATE_FORMATTER));
                    startWeek = startWeek.plus(1, ChronoUnit.WEEKS);
                }
                break;

            case "day":
            default:
                LocalDate startDay = start.toLocalDate();
                LocalDate endDay = end.toLocalDate();
                
                while (!startDay.isAfter(endDay)) {
                    categories.add(startDay.format(DATE_FORMATTER));
                    startDay = startDay.plus(1, ChronoUnit.DAYS);
                }
        }

        return categories;
    }

    private String getPeriodKey(LocalDateTime time, String periodType) {
        if (time == null) {
            return "";
        }

        switch (periodType) {
            case "month":
                return time.toLocalDate().withDayOfMonth(1).format(MONTH_FORMATTER);
            case "week":
                return time.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .format(DATE_FORMATTER);
            case "day":
            default:
                return time.toLocalDate().format(DATE_FORMATTER);
        }
    }
}
