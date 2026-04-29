package com.tobacco.cleaning.controller.statistics;

import com.tobacco.cleaning.common.Result;
import com.tobacco.cleaning.dto.AgentStatisticsQueryDTO;
import com.tobacco.cleaning.service.statistics.AgentUsageStatisticsService;
import com.tobacco.cleaning.vo.AgentStatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Api(tags = "清洗剂使用统计")
@RestController
@RequestMapping("/statistics/agent")
@RequiredArgsConstructor
public class AgentUsageStatisticsController {

    private final AgentUsageStatisticsService agentUsageStatisticsService;

    @ApiOperation("获取清洗剂使用统计（包含所有图表数据）")
    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('statistics:view')")
    public Result<AgentStatisticsVO> getOverview(
            @RequestParam(required = false) String periodType,
            @RequestParam(required = false) String dimension,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) Integer deviceType,
            @RequestParam(required = false) String workshop,
            @RequestParam(required = false) Long deviceId) {
        
        AgentStatisticsQueryDTO query = AgentStatisticsQueryDTO.builder()
            .periodType(periodType)
            .dimension(dimension)
            .startTime(startTime)
            .endTime(endTime)
            .deviceType(deviceType)
            .workshop(workshop)
            .deviceId(deviceId)
            .build();
        
        AgentStatisticsVO statistics = agentUsageStatisticsService.getStatistics(query);
        return Result.success(statistics);
    }

    @ApiOperation("获取趋势折线图数据（ECharts直接可用）")
    @GetMapping("/trend-chart")
    @PreAuthorize("hasAuthority('statistics:view')")
    public Result<AgentStatisticsVO> getTrendChart(
            @RequestParam(required = false) String periodType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) Integer deviceType,
            @RequestParam(required = false) String workshop,
            @RequestParam(required = false) Long deviceId) {
        
        AgentStatisticsQueryDTO query = AgentStatisticsQueryDTO.builder()
            .periodType(periodType)
            .startTime(startTime)
            .endTime(endTime)
            .deviceType(deviceType)
            .workshop(workshop)
            .deviceId(deviceId)
            .chartType("line")
            .build();
        
        AgentStatisticsVO statistics = agentUsageStatisticsService.getTrendChart(query);
        return Result.success(statistics);
    }

    @ApiOperation("获取成本柱状图数据（ECharts直接可用）")
    @GetMapping("/cost-chart")
    @PreAuthorize("hasAuthority('statistics:view')")
    public Result<AgentStatisticsVO> getCostChart(
            @RequestParam(required = false) String dimension,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) Integer deviceType,
            @RequestParam(required = false) String workshop,
            @RequestParam(required = false) Long deviceId) {
        
        AgentStatisticsQueryDTO query = AgentStatisticsQueryDTO.builder()
            .dimension(dimension)
            .startTime(startTime)
            .endTime(endTime)
            .deviceType(deviceType)
            .workshop(workshop)
            .deviceId(deviceId)
            .chartType("bar")
            .build();
        
        AgentStatisticsVO statistics = agentUsageStatisticsService.getCostChart(query);
        return Result.success(statistics);
    }

    @ApiOperation("按时间区间统计（POST方式）")
    @PostMapping("/by-time")
    @PreAuthorize("hasAuthority('statistics:view')")
    public Result<AgentStatisticsVO> getByTime(@RequestBody AgentStatisticsQueryDTO query) {
        if (query == null) {
            query = new AgentStatisticsQueryDTO();
        }
        query.setChartType("line");
        AgentStatisticsVO statistics = agentUsageStatisticsService.getTrendChart(query);
        return Result.success(statistics);
    }

    @ApiOperation("按维度统计（POST方式）")
    @PostMapping("/by-dimension")
    @PreAuthorize("hasAuthority('statistics:view')")
    public Result<AgentStatisticsVO> getByDimension(@RequestBody AgentStatisticsQueryDTO query) {
        if (query == null) {
            query = new AgentStatisticsQueryDTO();
        }
        query.setChartType("bar");
        AgentStatisticsVO statistics = agentUsageStatisticsService.getCostChart(query);
        return Result.success(statistics);
    }
}
